import 'package:flutter/material.dart';
import '../models/event_model.dart';
import '../models/ticket_model.dart';

class UserSession {
  final String name;
  final String email;
  final bool isAdmin;

  UserSession({
    required this.name,
    required this.email,
    required this.isAdmin,
  });
}

class CheckInLog {
  final String ticketCode;
  final String eventTitle;
  final String buyerName;
  final int quantity;
  final DateTime timestamp;
  final bool success;
  final String message;

  CheckInLog({
    required this.ticketCode,
    required this.eventTitle,
    required this.buyerName,
    required this.quantity,
    required this.timestamp,
    required this.success,
    required this.message,
  });
}

class AppProvider extends ChangeNotifier {
  UserSession? _currentUser;
  UserSession? get currentUser => _currentUser;

  final List<EventModel> _events = [
    EventModel(
      id: 'EVT01',
      title: 'Đêm Nhạc Giao Hưởng & Ánh Sáng Sài Gòn',
      category: 'Âm nhạc',
      location: 'Nhà hát Thành Phố, Quận 1, TP.HCM',
      dateTime: DateTime.now().add(const Duration(days: 5, hours: 19)),
      price: 450000,
      totalTickets: 120,
      soldTickets: 118,
      description:
          'Chương trình hòa nhạc kết hợp trình diễn ánh sáng nghệ thuật đương đại với dàn nhạc giao hưởng 60 nhạc công.',
      bannerColorHex: '1E3A8A',
      gateName: 'Cổng A - VIP & Phổ thông',
    ),
    EventModel(
      id: 'EVT02',
      title: 'Diễn Đàn Công Nghệ AI & Chuyển Đổi Số 2026',
      category: 'Hội thảo',
      location: 'Trung tâm Hội nghị White Palace, TP.HCM',
      dateTime: DateTime.now().add(const Duration(days: 10, hours: 8)),
      price: 300000,
      totalTickets: 200,
      soldTickets: 145,
      description:
          'Quy tụ hơn 30 diễn giả hàng đầu trong lĩnh vực Trí tuệ nhân tạo, Điện toán đám mây và An toàn thông tin.',
      bannerColorHex: '0F766E',
      gateName: 'Cổng B - Khu Triển Lãm',
    ),
    EventModel(
      id: 'EVT03',
      title: 'Lễ Hội Ẩm Thực & Văn Hóa Đường Phố',
      category: 'Lễ hội',
      location: 'Công viên Bờ Sông Sài Gòn, Thủ Đức',
      dateTime: DateTime.now().add(const Duration(days: 3, hours: 16)),
      price: 150000,
      totalTickets: 50,
      soldTickets: 50,
      description:
          'Trải nghiệm hơn 80 gian hàng ẩm thực đặc sắc ba miền cùng các tiết mục biểu diễn đường phố sôi động.',
      bannerColorHex: 'B45309',
      gateName: 'Cổng Chính - Số 01',
    ),
    EventModel(
      id: 'EVT04',
      title: 'Giải Chạy Đêm Thành Phố - Night Run 10KM',
      category: 'Thể thao',
      location: 'Phố đi bộ Nguyễn Huệ, Quận 1, TP.HCM',
      dateTime: DateTime.now().add(const Duration(days: 14, hours: 20)),
      price: 350000,
      totalTickets: 300,
      soldTickets: 210,
      description:
          'Cung đường chạy xuyên trung tâm thành phố về đêm với hệ thống chip tính giờ tự động và trạm tiếp nước tiêu chuẩn.',
      bannerColorHex: '4338CA',
      gateName: 'Cổng Xuất Phát - Khu A',
    ),
  ];

  final List<TicketModel> _tickets = [];
  final List<CheckInLog> _checkInLogs = [];

  AppProvider() {
    // Khởi tạo sẵn 1 vé mẫu để người dùng và Admin có thể kiểm thử quét cổng ngay
    final sampleEvent = _events[1];
    _tickets.add(
      TicketModel(
        ticketCode: 'VE-2026-8899',
        eventId: sampleEvent.id,
        eventTitle: sampleEvent.title,
        eventLocation: sampleEvent.location,
        eventDateTime: sampleEvent.dateTime,
        gateName: sampleEvent.gateName,
        buyerName: 'Nguyễn Thanh Tiến',
        buyerEmail: 'khachhang@event.vn',
        quantity: 2,
        totalAmount: sampleEvent.price * 2,
        paymentMethod: 'Ví MoMo',
        bookedAt: DateTime.now().subtract(const Duration(hours: 3)),
      ),
    );
  }

  List<EventModel> get events => List.unmodifiable(_events);
  List<TicketModel> get allTickets => List.unmodifiable(_tickets);
  List<CheckInLog> get checkInLogs => List.unmodifiable(_checkInLogs);

  List<TicketModel> get userTickets {
    if (_currentUser == null) return [];
    if (_currentUser!.isAdmin) return List.unmodifiable(_tickets);
    return _tickets
        .where((t) => t.buyerEmail.toLowerCase() == _currentUser!.email.toLowerCase())
        .toList();
  }

  bool login({required String email, required String password, required bool asAdmin}) {
    if (email.trim().isEmpty || password.trim().isEmpty) return false;
    final cleanEmail = email.trim();
    final displayName = asAdmin
        ? 'Quản Trị Viên Hệ Thống'
        : (cleanEmail.contains('khachhang') ? 'Nguyễn Thanh Tiến' : cleanEmail.split('@').first);

    _currentUser = UserSession(
      name: displayName,
      email: cleanEmail,
      isAdmin: asAdmin,
    );
    notifyListeners();
    return true;
  }

  void logout() {
    _currentUser = null;
    notifyListeners();
  }

  // Đặt vé & thanh toán
  TicketModel? bookTicket({
    required String eventId,
    required int quantity,
    required String paymentMethod,
  }) {
    if (_currentUser == null) return null;
    final index = _events.indexWhere((e) => e.id == eventId);
    if (index == -1) return null;

    final event = _events[index];
    if (event.isSoldOut || quantity <= 0 || quantity > event.remainingTickets) {
      return null;
    }

    event.soldTickets += quantity;

    final randomSuffix = (1000 + (_tickets.length * 137 + DateTime.now().millisecond) % 8999);
    final ticketCode = 'VE-${DateTime.now().year}-$randomSuffix';

    final newTicket = TicketModel(
      ticketCode: ticketCode,
      eventId: event.id,
      eventTitle: event.title,
      eventLocation: event.location,
      eventDateTime: event.dateTime,
      gateName: event.gateName,
      buyerName: _currentUser!.name,
      buyerEmail: _currentUser!.email,
      quantity: quantity,
      totalAmount: event.price * quantity,
      paymentMethod: paymentMethod,
      bookedAt: DateTime.now(),
    );

    _tickets.insert(0, newTicket);
    notifyListeners();
    return newTicket;
  }

  // Admin: Thêm sự kiện
  void addEvent(EventModel event) {
    _events.insert(0, event);
    notifyListeners();
  }

  // Admin: Cập nhật sự kiện
  void updateEvent(EventModel updated) {
    final index = _events.indexWhere((e) => e.id == updated.id);
    if (index != -1) {
      _events[index] = updated;
      notifyListeners();
    }
  }

  // Admin: Xóa sự kiện
  void deleteEvent(String eventId) {
    _events.removeWhere((e) => e.id == eventId);
    notifyListeners();
  }

  // Admin: Kiểm soát cổng (Check-in vé qua mã QR)
  Map<String, dynamic> verifyAndCheckInTicket(String rawCode) {
    final code = rawCode.trim().toUpperCase();
    if (code.isEmpty) {
      return {'success': false, 'message': 'Vui lòng nhập hoặc quét mã vé hợp lệ.'};
    }

    final index = _tickets.indexWhere((t) => t.ticketCode.toUpperCase() == code);
    if (index == -1) {
      _checkInLogs.insert(
        0,
        CheckInLog(
          ticketCode: code,
          eventTitle: 'Không xác định',
          buyerName: 'Khách vãng lai',
          quantity: 0,
          timestamp: DateTime.now(),
          success: false,
          message: 'Mã vé không tồn tại trên hệ thống',
        ),
      );
      notifyListeners();
      return {'success': false, 'message': 'TỪ CHỐI: Mã vé "$code" không tồn tại!'};
    }

    final ticket = _tickets[index];
    if (ticket.isCheckedIn) {
      _checkInLogs.insert(
        0,
        CheckInLog(
          ticketCode: ticket.ticketCode,
          eventTitle: ticket.eventTitle,
          buyerName: ticket.buyerName,
          quantity: ticket.quantity,
          timestamp: DateTime.now(),
          success: false,
          message: 'Vé đã qua cổng trước đó',
        ),
      );
      notifyListeners();
      return {
        'success': false,
        'message': 'CẢNH BÁO TRÙNG VÉ: Mã ${ticket.ticketCode} đã check-in trước đó!',
        'ticket': ticket,
      };
    }

    ticket.isCheckedIn = true;
    ticket.checkedInAt = DateTime.now();

    _checkInLogs.insert(
      0,
      CheckInLog(
        ticketCode: ticket.ticketCode,
        eventTitle: ticket.eventTitle,
        buyerName: ticket.buyerName,
        quantity: ticket.quantity,
        timestamp: DateTime.now(),
        success: true,
        message: 'Hợp lệ - Cho phép qua ${ticket.gateName}',
      ),
    );
    notifyListeners();

    return {
      'success': true,
      'message': 'HỢP LỆ: Mời khách ${ticket.buyerName} (${ticket.quantity} vé) qua ${ticket.gateName}.',
      'ticket': ticket,
    };
  }
}
