class TicketModel {
  final String ticketCode;
  final String eventId;
  final String eventTitle;
  final String eventLocation;
  final DateTime eventDateTime;
  final String gateName;
  final String buyerName;
  final String buyerEmail;
  final int quantity;
  final double totalAmount;
  final String paymentMethod;
  final DateTime bookedAt;
  bool isCheckedIn;
  DateTime? checkedInAt;

  TicketModel({
    required this.ticketCode,
    required this.eventId,
    required this.eventTitle,
    required this.eventLocation,
    required this.eventDateTime,
    required this.gateName,
    required this.buyerName,
    required this.buyerEmail,
    required this.quantity,
    required this.totalAmount,
    required this.paymentMethod,
    required this.bookedAt,
    this.isCheckedIn = false,
    this.checkedInAt,
  });
}
