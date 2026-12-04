import os
import secrets
import sqlite3
from contextlib import closing
from typing import Annotated

from fastapi import Depends, FastAPI, HTTPException
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer
from pydantic import BaseModel, Field

app = FastAPI(title="Đề 24 · API demo", version="0.1.0")
bearer = HTTPBearer(auto_error=False)
sessions: dict[str, str] = {}
event = {
    "id": 1,
    "name": "Hội chợ sinh viên",
    "ticket_types": [{"id": 1, "name": "Vé thường", "price_vnd": 50000}],
}


class Login(BaseModel):
    username: str
    password: str


class Order(BaseModel):
    event_id: int
    ticket_type_id: int
    quantity: Annotated[int, Field(ge=1, le=1)] = 1


class CheckIn(BaseModel):
    event_id: int
    qr_token: Annotated[str, Field(min_length=1, max_length=256)]


def require_role(role: str):
    def authorize(credentials: Annotated[HTTPAuthorizationCredentials | None, Depends(bearer)]):
        roles_by_token = {token: name for name, token in sessions.copy().items()}
        if credentials is None or credentials.credentials not in roles_by_token:
            raise HTTPException(401, "UNAUTHORIZED", headers={"WWW-Authenticate": "Bearer"})
        if roles_by_token[credentials.credentials] != role:
            raise HTTPException(403, "FORBIDDEN")

    return Depends(authorize)


def database():
    connection = sqlite3.connect(os.getenv("DEMO_DB_PATH", "demo.sqlite3"))
    with connection:
        connection.execute("""
            CREATE TABLE IF NOT EXISTS demo_tickets (
                id INTEGER PRIMARY KEY,
                event_id INTEGER NOT NULL,
                qr_token TEXT NOT NULL UNIQUE,
                used INTEGER NOT NULL DEFAULT 0
            )
        """)
    return connection


@app.get("/health")
def health():
    with closing(database()) as connection:
        connection.execute("SELECT 1 FROM demo_tickets LIMIT 1").fetchone()
    return {"status": "ok"}


@app.post("/auth/login")
def login(body: Login):
    role_config = {
        "customer": "DEMO_CUSTOMER_PASSWORD",
        "gate": "DEMO_GATE_PASSWORD",
    }
    variable = role_config.get(body.username)
    password = os.getenv(variable, "") if variable else ""
    if not password or not secrets.compare_digest(body.password.encode(), password.encode()):
        raise HTTPException(401, "INVALID_CREDENTIALS", headers={"WWW-Authenticate": "Bearer"})
    # A new login replaces the previous session for this demo account.
    token = secrets.token_urlsafe(32)
    sessions[body.username] = token
    return {"access_token": token, "token_type": "bearer", "role": body.username}


@app.get("/events")
def events():
    return {"events": [event]}


@app.post("/orders", status_code=201, dependencies=[require_role("customer")])
def create_order(body: Order):
    ticket_type = event["ticket_types"][0]
    if body.event_id != event["id"] or body.ticket_type_id != ticket_type["id"]:
        raise HTTPException(404, "TICKET_TYPE_NOT_FOUND")
    qr_token = secrets.token_urlsafe(32)
    with closing(database()) as connection, connection:
        ticket_id = connection.execute(
            "INSERT INTO demo_tickets (event_id, qr_token) VALUES (?, ?)",
            (body.event_id, qr_token),
        ).lastrowid
    return {
        "order_id": ticket_id,
        "total_vnd": ticket_type["price_vnd"],
        "tickets": [{"id": ticket_id, "event_id": body.event_id, "qr_token": qr_token}],
    }


@app.post("/check-ins", dependencies=[require_role("gate")])
def check_in(body: CheckIn):
    with closing(database()) as connection, connection:
        # The conditional write and subsequent classification share one transaction.
        updated = connection.execute(
            "UPDATE demo_tickets SET used = 1 WHERE qr_token = ? AND event_id = ? AND used = 0",
            (body.qr_token, body.event_id),
        ).rowcount
        ticket = connection.execute(
            "SELECT id, event_id FROM demo_tickets WHERE qr_token = ?", (body.qr_token,)
        ).fetchone()
        if ticket is None:
            raise HTTPException(404, "VE_KHONG_TON_TAI")
        ticket_id, event_id = ticket
        if event_id != body.event_id:
            return {"result": "SAI_SU_KIEN"}
        return {"result": "HOP_LE" if updated else "DA_DUNG", "ticket_id": ticket_id}
