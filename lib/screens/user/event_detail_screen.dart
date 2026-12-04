import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import 'package:provider/provider.dart';
import '../../models/event_model.dart';
import '../../providers/app_provider.dart';
import '../../widgets/mobile_shell.dart';
import 'ticket_qr_screen.dart';

class EventDetailScreen extends StatefulWidget {
  final String eventId;

  const EventDetailScreen({super.key, required this.eventId});

  @override
  State<EventDetailScreen> createState() => _EventDetailScreenState();
}

class _EventDetailScreenState extends State<EventDetailScreen> {
  int _quantity = 1;
  String _selectedPayment = 'Ví MoMo';

  final List<String> _paymentMethods = [
    'Ví MoMo',
    'Chuyển khoản Ngân hàng (VietQR)',
    'Thẻ tín dụng / Ghi nợ (Visa/Master)',
    'ZaloPay',
  ];

  void _processBooking(EventModel event) {
    final provider = context.read<AppProvider>();
    final safeQty = event.remainingTickets > 0
        ? _quantity.clamp(1, event.remainingTickets)
        : 0;

    if (safeQty <= 0 || event.isSoldOut) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(
          content: Text('Không thể đặt vé. Sự kiện đã hết vé hoặc vượt quá số lượng còn lại!'),
          backgroundColor: Colors.redAccent,
        ),
      );
      return;
    }

    final ticket = provider.bookTicket(
      eventId: event.id,
      quantity: safeQty,
      paymentMethod: _selectedPayment,
    );

    if (!mounted) return;

    if (ticket != null) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(
          content: Text('Thanh toán thành công! Mã QR vé của bạn đã sẵn sàng.'),
          backgroundColor: Color(0xFF16A34A),
        ),
      );
      Navigator.pushReplacement(
        context,
        MaterialPageRoute(builder: (_) => TicketQrScreen(ticket: ticket)),
      );
    } else {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(
          content: Text('Không thể đặt vé. Sự kiện đã hết vé hoặc vượt quá số lượng còn lại!'),
          backgroundColor: Colors.redAccent,
        ),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    final provider = context.watch<AppProvider>();
    if (provider.events.isEmpty) {
      return const MobileShell(
        child: Center(child: Text('Không có dữ liệu sự kiện.')),
      );
    }

    final event = provider.events.firstWhere(
      (e) => e.id == widget.eventId,
      orElse: () => provider.events.first,
    );
    final currencyFormat = NumberFormat.currency(locale: 'vi_VN', symbol: 'đ', decimalDigits: 0);
    final dateFormat = DateFormat('EEEE, dd/MM/yyyy • HH:mm');
    final bannerColor = Color(int.parse('FF${event.bannerColorHex}', radix: 16));
    final displayQty = event.remainingTickets > 0
        ? _quantity.clamp(1, event.remainingTickets)
        : 1;

    return MobileShell(
      appBar: AppBar(
        title: const Text('Chi Tiết & Đặt Vé', style: TextStyle(fontSize: 17, fontWeight: FontWeight.w700)),
        backgroundColor: bannerColor,
        foregroundColor: Colors.white,
      ),
      child: SingleChildScrollView(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Container(
              width: double.infinity,
              padding: const EdgeInsets.all(18),
              decoration: BoxDecoration(
                color: bannerColor,
                borderRadius: BorderRadius.circular(16),
              ),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      Chip(
                        label: Text(event.category),
                        backgroundColor: Colors.white,
                        labelStyle: TextStyle(color: bannerColor, fontWeight: FontWeight.w700, fontSize: 12),
                      ),
                      Container(
                        padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 5),
                        decoration: BoxDecoration(
                          color: event.isSoldOut ? const Color(0xFFDC2626) : Colors.black38,
                          borderRadius: BorderRadius.circular(8),
                        ),
                        child: Text(
                          event.isSoldOut
                              ? 'ĐÃ HẾT VÉ'
                              : 'Còn lại: ${event.remainingTickets}/${event.totalTickets} vé',
                          style: const TextStyle(color: Colors.white, fontWeight: FontWeight.w700, fontSize: 12),
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 10),
                  Text(
                    event.title,
                    style: const TextStyle(color: Colors.white, fontSize: 20, fontWeight: FontWeight.w800),
                  ),
                ],
              ),
            ),
            const SizedBox(height: 16),

            Card(
              shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(14)),
              child: Padding(
                padding: const EdgeInsets.all(16),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    _infoRow(Icons.access_time_filled_rounded, 'Thời gian', dateFormat.format(event.dateTime)),
                    const Divider(height: 20),
                    _infoRow(Icons.location_on_rounded, 'Địa điểm', event.location),
                    const Divider(height: 20),
                    _infoRow(Icons.door_sliding_rounded, 'Cổng kiểm soát', event.gateName),
                    const Divider(height: 20),
                    const Text(
                      'Mô tả sự kiện',
                      style: TextStyle(fontWeight: FontWeight.w700, fontSize: 14, color: Color(0xFF0F172A)),
                    ),
                    const SizedBox(height: 6),
                    Text(
                      event.description,
                      style: const TextStyle(fontSize: 13.5, height: 1.45, color: Color(0xFF475569)),
                    ),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 16),

            if (event.isSoldOut)
              Container(
                width: double.infinity,
                padding: const EdgeInsets.all(20),
                decoration: BoxDecoration(
                  color: const Color(0xFFFEF2F2),
                  borderRadius: BorderRadius.circular(14),
                  border: Border.all(color: const Color(0xFFFECACA)),
                ),
                child: Column(
                  children: const [
                    Icon(Icons.error_outline_rounded, color: Color(0xFFDC2626), size: 42),
                    SizedBox(height: 8),
                    Text(
                      'SỰ KIỆN ĐÃ HẾT VÉ',
                      style: TextStyle(fontSize: 16, fontWeight: FontWeight.w800, color: Color(0xFFDC2626)),
                    ),
                    SizedBox(height: 4),
                    Text(
                      'Toàn bộ vé phát hành cho sự kiện này đã được đặt hết.',
                      textAlign: TextAlign.center,
                      style: TextStyle(fontSize: 13, color: Color(0xFF7F1D1D)),
                    ),
                  ],
                ),
              )
            else
              Card(
                shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(14)),
                child: Padding(
                  padding: const EdgeInsets.all(16),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      const Text(
                        'Thông Tin Đặt Vé & Thanh Toán',
                        style: TextStyle(fontSize: 15, fontWeight: FontWeight.w800, color: Color(0xFF0F172A)),
                      ),
                      const SizedBox(height: 14),
                      Row(
                        mainAxisAlignment: MainAxisAlignment.spaceBetween,
                        children: [
                          const Text('Số lượng vé:', style: TextStyle(fontSize: 14, fontWeight: FontWeight.w600)),
                          Row(
                            children: [
                              IconButton(
                                onPressed: displayQty > 1
                                    ? () => setState(() => _quantity = displayQty - 1)
                                    : null,
                                icon: const Icon(Icons.remove_circle_outline),
                                color: const Color(0xFF1D4ED8),
                              ),
                              Text(
                                '$displayQty',
                                style: const TextStyle(fontSize: 17, fontWeight: FontWeight.w800),
                              ),
                              IconButton(
                                onPressed: displayQty < event.remainingTickets
                                    ? () => setState(() => _quantity = displayQty + 1)
                                    : null,
                                icon: const Icon(Icons.add_circle_outline),
                                color: const Color(0xFF1D4ED8),
                              ),
                            ],
                          ),
                        ],
                      ),
                      const SizedBox(height: 10),
                      const Text('Phương thức thanh toán:', style: TextStyle(fontSize: 14, fontWeight: FontWeight.w600)),
                      const SizedBox(height: 8),
                      DropdownButtonFormField<String>(
                        value: _selectedPayment,
                        decoration: InputDecoration(
                          border: OutlineInputBorder(borderRadius: BorderRadius.circular(10)),
                          contentPadding: const EdgeInsets.symmetric(horizontal: 12, vertical: 10),
                        ),
                        items: _paymentMethods
                            .map((m) => DropdownMenuItem(value: m, child: Text(m, style: const TextStyle(fontSize: 13.5))))
                            .toList(),
                        onChanged: (val) {
                          if (val != null) setState(() => _selectedPayment = val);
                        },
                      ),
                      const Divider(height: 24),
                      Row(
                        mainAxisAlignment: MainAxisAlignment.spaceBetween,
                        children: [
                          const Text('Tổng thanh toán:', style: TextStyle(fontSize: 14.5, fontWeight: FontWeight.w600)),
                          Text(
                            currencyFormat.format(event.price * displayQty),
                            style: const TextStyle(
                              fontSize: 19,
                              fontWeight: FontWeight.w800,
                              color: Color(0xFF1D4ED8),
                            ),
                          ),
                        ],
                      ),
                      const SizedBox(height: 16),
                      SizedBox(
                        width: double.infinity,
                        child: ElevatedButton.icon(
                          onPressed: () => _processBooking(event),
                          icon: const Icon(Icons.payment_rounded),
                          label: const Text(
                            'THANH TOÁN & NHẬN MÃ QR',
                            style: TextStyle(fontWeight: FontWeight.w700, fontSize: 14.5),
                          ),
                          style: ElevatedButton.styleFrom(
                            backgroundColor: const Color(0xFF16A34A),
                            foregroundColor: Colors.white,
                            padding: const EdgeInsets.symmetric(vertical: 15),
                            shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
                          ),
                        ),
                      ),
                    ],
                  ),
                ),
              ),
          ],
        ),
      ),
    );
  }

  Widget _infoRow(IconData icon, String label, String value) {
    return Row(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Icon(icon, size: 20, color: const Color(0xFF1D4ED8)),
        const SizedBox(width: 10),
        Expanded(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(label, style: const TextStyle(fontSize: 12, color: Color(0xFF64748B))),
              const SizedBox(height: 2),
              Text(value, style: const TextStyle(fontSize: 13.5, fontWeight: FontWeight.w600, color: Color(0xFF0F172A))),
            ],
          ),
        ),
      ],
    );
  }
}