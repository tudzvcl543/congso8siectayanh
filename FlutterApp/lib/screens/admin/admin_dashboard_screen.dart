import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import 'package:provider/provider.dart';
import '../../models/event_model.dart';
import '../../providers/app_provider.dart';
import '../../widgets/mobile_shell.dart';

class AdminDashboardScreen extends StatefulWidget {
  const AdminDashboardScreen({super.key});

  @override
  State<AdminDashboardScreen> createState() => _AdminDashboardScreenState();
}

class _AdminDashboardScreenState extends State<AdminDashboardScreen> {
  int _tabIndex = 0;
  final _ticketCodeController = TextEditingController();
  Map<String, dynamic>? _lastScanResult;

  @override
  void dispose() {
    _ticketCodeController.dispose();
    super.dispose();
  }

  void _openEventForm({EventModel? existingEvent}) {
    final isEdit = existingEvent != null;
    final titleCtrl = TextEditingController(text: existingEvent?.title ?? '');
    final locationCtrl = TextEditingController(text: existingEvent?.location ?? '');
    final priceCtrl = TextEditingController(text: existingEvent?.price.toInt().toString() ?? '250000');
    final totalCtrl = TextEditingController(text: existingEvent?.totalTickets.toString() ?? '100');
    final soldCtrl = TextEditingController(text: existingEvent?.soldTickets.toString() ?? '0');
    final gateCtrl = TextEditingController(text: existingEvent?.gateName ?? 'Cổng A - Cổng Chính');
    final descCtrl = TextEditingController(text: existingEvent?.description ?? '');
    String selectedCategory = existingEvent?.category ?? 'Âm nhạc';
    String selectedColor = existingEvent?.bannerColorHex ?? '1E3A8A';

    final categories = ['Âm nhạc', 'Hội thảo', 'Lễ hội', 'Thể thao'];
    final colors = {
      'Xanh Dương': '1E3A8A',
      'Xanh Ngọc': '0F766E',
      'Vàng Hổ Phách': 'B45309',
      'Tím Chàm': '4338CA',
    };

    showModalBottomSheet(
      context: context,
      isScrollControlled: true,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(20)),
      ),
      builder: (ctx) {
        return StatefulBuilder(
          builder: (ctx, setModalState) {
            return Padding(
              padding: EdgeInsets.fromLTRB(
                20,
                20,
                20,
                MediaQuery.of(ctx).viewInsets.bottom + 20,
              ),
              child: SingleChildScrollView(
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    Text(
                      isEdit ? 'Chỉnh Sửa Sự Kiện' : 'Thêm Sự Kiện Mới',
                      style: const TextStyle(fontSize: 18, fontWeight: FontWeight.w800),
                    ),
                    const SizedBox(height: 14),
                    TextField(
                      controller: titleCtrl,
                      decoration: const InputDecoration(labelText: 'Tên sự kiện *', border: OutlineInputBorder()),
                    ),
                    const SizedBox(height: 12),
                    Row(
                      children: [
                        Expanded(
                          child: DropdownButtonFormField<String>(
                            value: selectedCategory,
                            decoration: const InputDecoration(labelText: 'Danh mục', border: OutlineInputBorder()),
                            items: categories.map((c) => DropdownMenuItem(value: c, child: Text(c))).toList(),
                            onChanged: (v) {
                              if (v != null) setModalState(() => selectedCategory = v);
                            },
                          ),
                        ),
                        const SizedBox(width: 10),
                        Expanded(
                          child: DropdownButtonFormField<String>(
                            value: selectedColor,
                            decoration: const InputDecoration(labelText: 'Màu thẻ', border: OutlineInputBorder()),
                            items: colors.entries
                                .map((e) => DropdownMenuItem(value: e.value, child: Text(e.key)))
                                .toList(),
                            onChanged: (v) {
                              if (v != null) setModalState(() => selectedColor = v);
                            },
                          ),
                        ),
                      ],
                    ),
                    const SizedBox(height: 12),
                    TextField(
                      controller: locationCtrl,
                      decoration: const InputDecoration(labelText: 'Địa điểm tổ chức *', border: OutlineInputBorder()),
                    ),
                    const SizedBox(height: 12),
                    TextField(
                      controller: gateCtrl,
                      decoration: const InputDecoration(labelText: 'Cổng kiểm soát vé', border: OutlineInputBorder()),
                    ),
                    const SizedBox(height: 12),
                    Row(
                      children: [
                        Expanded(
                          child: TextField(
                            controller: priceCtrl,
                            keyboardType: TextInputType.number,
                            decoration: const InputDecoration(labelText: 'Giá vé (VNĐ)', border: OutlineInputBorder()),
                          ),
                        ),
                        const SizedBox(width: 10),
                        Expanded(
                          child: TextField(
                            controller: totalCtrl,
                            keyboardType: TextInputType.number,
                            decoration: const InputDecoration(labelText: 'Tổng số vé', border: OutlineInputBorder()),
                          ),
                        ),
                        const SizedBox(width: 10),
                        Expanded(
                          child: TextField(
                            controller: soldCtrl,
                            keyboardType: TextInputType.number,
                            decoration: const InputDecoration(labelText: 'Đã bán', border: OutlineInputBorder()),
                          ),
                        ),
                      ],
                    ),
                    const SizedBox(height: 12),
                    TextField(
                      controller: descCtrl,
                      maxLines: 2,
                      decoration: const InputDecoration(labelText: 'Mô tả chi tiết', border: OutlineInputBorder()),
                    ),
                    const SizedBox(height: 16),
                    ElevatedButton(
                      onPressed: () {
                        if (titleCtrl.text.trim().isEmpty || locationCtrl.text.trim().isEmpty) {
                          return;
                        }
                        final total = int.tryParse(totalCtrl.text) ?? 100;
                        final sold = (int.tryParse(soldCtrl.text) ?? 0).clamp(0, total);
                        final price = double.tryParse(priceCtrl.text) ?? 200000;

                        final provider = context.read<AppProvider>();
                        if (isEdit) {
                          provider.updateEvent(
                            EventModel(
                              id: existingEvent.id,
                              title: titleCtrl.text.trim(),
                              category: selectedCategory,
                              location: locationCtrl.text.trim(),
                              dateTime: existingEvent.dateTime,
                              price: price,
                              totalTickets: total,
                              soldTickets: sold,
                              description: descCtrl.text.trim(),
                              bannerColorHex: selectedColor,
                              gateName: gateCtrl.text.trim(),
                            ),
                          );
                        } else {
                          provider.addEvent(
                            EventModel(
                              id: 'EVT${DateTime.now().millisecondsSinceEpoch % 10000}',
                              title: titleCtrl.text.trim(),
                              category: selectedCategory,
                              location: locationCtrl.text.trim(),
                              dateTime: DateTime.now().add(const Duration(days: 7, hours: 19)),
                              price: price,
                              totalTickets: total,
                              soldTickets: sold,
                              description: descCtrl.text.trim().isEmpty
                                  ? 'Sự kiện được quản lý trực tiếp bởi hệ thống EventGate Pro.'
                                  : descCtrl.text.trim(),
                              bannerColorHex: selectedColor,
                              gateName: gateCtrl.text.trim(),
                            ),
                          );
                        }
                        Navigator.pop(ctx);
                      },
                      style: ElevatedButton.styleFrom(
                        backgroundColor: const Color(0xFF0F172A),
                        foregroundColor: Colors.white,
                        padding: const EdgeInsets.symmetric(vertical: 14),
                      ),
                      child: Text(isEdit ? 'LƯU THAY ĐỔI' : 'TẠO SỰ KIỆN'),
                    ),
                  ],
                ),
              ),
            );
          },
        );
      },
    );
  }

  void _confirmDelete(EventModel event) {
    showDialog(
      context: context,
      builder: (ctx) => AlertDialog(
        title: const Text('Xác nhận xóa sự kiện'),
        content: Text('Bạn có chắc chắn muốn xóa sự kiện "${event.title}" không?'),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx), child: const Text('Hủy')),
          ElevatedButton(
            style: ElevatedButton.styleFrom(backgroundColor: Colors.red, foregroundColor: Colors.white),
            onPressed: () {
              context.read<AppProvider>().deleteEvent(event.id);
              Navigator.pop(ctx);
            },
            child: const Text('Xóa sự kiện'),
          ),
        ],
      ),
    );
  }

  void _handleGateScan([String? presetCode]) {
    final codeToScan = presetCode ?? _ticketCodeController.text;
    final res = context.read<AppProvider>().verifyAndCheckInTicket(codeToScan);
    setState(() {
      _lastScanResult = res;
      if (presetCode != null) {
        _ticketCodeController.text = presetCode;
      }
    });
  }

  @override
  Widget build(BuildContext context) {
    final provider = context.watch<AppProvider>();
    final currencyFormat = NumberFormat.currency(locale: 'vi_VN', symbol: 'đ', decimalDigits: 0);

    final totalTicketsSold = provider.events.fold<int>(0, (sum, e) => sum + e.soldTickets);
    final checkedInCount = provider.allTickets.where((t) => t.isCheckedIn).length;

    return MobileShell(
      appBar: AppBar(
        backgroundColor: const Color(0xFF0F172A),
        foregroundColor: Colors.white,
        title: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(
              _tabIndex == 0 ? 'Quản Trị Sự Kiện (Admin)' : 'Trạm Kiểm Soát Cổng QR',
              style: const TextStyle(fontSize: 17, fontWeight: FontWeight.w700),
            ),
            const Text(
              'Hệ thống điều hành & soát vé trực tuyến',
              style: TextStyle(fontSize: 11.5, color: Colors.white70),
            ),
          ],
        ),
        actions: [
          IconButton(
            tooltip: 'Đăng xuất',
            icon: const Icon(Icons.logout_rounded),
            onPressed: () => provider.logout(),
          ),
        ],
      ),
      floatingActionButton: _tabIndex == 0
          ? FloatingActionButton.extended(
              onPressed: () => _openEventForm(),
              backgroundColor: const Color(0xFF1D4ED8),
              foregroundColor: Colors.white,
              icon: const Icon(Icons.add_rounded),
              label: const Text('Thêm sự kiện', style: TextStyle(fontWeight: FontWeight.w700)),
            )
          : null,
      child: _tabIndex == 0
          ? _buildEventManagementTab(provider, currencyFormat, totalTicketsSold)
          : _buildGateControlTab(provider),
      bottomNavigationBar: BottomNavigationBar(
        currentIndex: _tabIndex,
        onTap: (i) => setState(() => _tabIndex = i),
        selectedItemColor: const Color(0xFF0F172A),
        items: [
          const BottomNavigationBarItem(
            icon: Icon(Icons.dashboard_customize_rounded),
            label: 'Quản lý Sự kiện',
          ),
          BottomNavigationBarItem(
            icon: const Icon(Icons.qr_code_scanner_rounded),
            label: 'Kiểm soát Cổng ($checkedInCount)',
          ),
        ],
      ),
    );
  }

  Widget _buildEventManagementTab(
    AppProvider provider,
    NumberFormat currencyFormat,
    int totalTicketsSold,
  ) {
    return ListView(
      padding: const EdgeInsets.fromLTRB(16, 16, 16, 84),
      children: [
        Row(
          children: [
            Expanded(
              child: _statCard('Tổng sự kiện', '${provider.events.length}', Icons.event_note, const Color(0xFF1D4ED8)),
            ),
            const SizedBox(width: 10),
            Expanded(
              child: _statCard('Vé đã phát hành', '$totalTicketsSold', Icons.confirmation_num, const Color(0xFF0F766E)),
            ),
          ],
        ),
        const SizedBox(height: 16),
        const Text(
          'Danh sách sự kiện đang quản lý',
          style: TextStyle(fontSize: 15, fontWeight: FontWeight.w800, color: Color(0xFF0F172A)),
        ),
        const SizedBox(height: 10),
        ...provider.events.map((event) {
          return Card(
            margin: const EdgeInsets.only(bottom: 12),
            shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(14)),
            child: Padding(
              padding: const EdgeInsets.all(14),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Row(
                    children: [
                      Expanded(
                        child: Text(
                          event.title,
                          style: const TextStyle(fontSize: 15, fontWeight: FontWeight.w700),
                        ),
                      ),
                      Container(
                        padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 4),
                        decoration: BoxDecoration(
                          color: event.isSoldOut ? const Color(0xFFDC2626) : const Color(0xFF16A34A),
                          borderRadius: BorderRadius.circular(6),
                        ),
                        child: Text(
                          event.isSoldOut ? 'HẾT VÉ' : 'Còn ${event.remainingTickets}/${event.totalTickets}',
                          style: const TextStyle(color: Colors.white, fontSize: 11, fontWeight: FontWeight.w800),
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 6),
                  Text(
                    '${event.location} • ${event.gateName}',
                    style: const TextStyle(fontSize: 12.5, color: Color(0xFF64748B)),
                  ),
                  const SizedBox(height: 4),
                  Text(
                    'Giá vé: ${currencyFormat.format(event.price)}',
                    style: const TextStyle(fontSize: 13, fontWeight: FontWeight.w600, color: Color(0xFF1D4ED8)),
                  ),
                  const Divider(height: 18),
                  Row(
                    mainAxisAlignment: MainAxisAlignment.end,
                    children: [
                      if (!event.isSoldOut)
                        TextButton.icon(
                          onPressed: () {
                            event.soldTickets = event.totalTickets;
                            provider.updateEvent(event);
                          },
                          icon: const Icon(Icons.block, size: 16, color: Colors.orange),
                          label: const Text('Đặt Hết Vé', style: TextStyle(color: Colors.orange, fontSize: 12.5)),
                        ),
                      TextButton.icon(
                        onPressed: () => _openEventForm(existingEvent: event),
                        icon: const Icon(Icons.edit_outlined, size: 17),
                        label: const Text('Sửa', style: TextStyle(fontSize: 12.5)),
                      ),
                      TextButton.icon(
                        onPressed: () => _confirmDelete(event),
                        icon: const Icon(Icons.delete_outline, size: 17, color: Colors.red),
                        label: const Text('Xóa', style: TextStyle(color: Colors.red, fontSize: 12.5)),
                      ),
                    ],
                  ),
                ],
              ),
            ),
          );
        }),
      ],
    );
  }

  Widget _buildGateControlTab(AppProvider provider) {
    final timeFormat = DateFormat('HH:mm:ss');

    return ListView(
      padding: const EdgeInsets.all(16),
      children: [
        Card(
          shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(16)),
          child: Padding(
            padding: const EdgeInsets.all(16),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                const Row(
                  children: [
                    Icon(Icons.qr_code_scanner_rounded, color: Color(0xFF1D4ED8), size: 26),
                    SizedBox(width: 8),
                    Text(
                      'Quét / Nhập Mã Vé Qua Cổng',
                      style: TextStyle(fontSize: 16, fontWeight: FontWeight.w800),
                    ),
                  ],
                ),
                const SizedBox(height: 12),
                TextField(
                  controller: _ticketCodeController,
                  textCapitalization: TextCapitalization.characters,
                  decoration: InputDecoration(
                    hintText: 'Ví dụ: VE-2026-8899',
                    labelText: 'Mã vé QR',
                    border: OutlineInputBorder(borderRadius: BorderRadius.circular(12)),
                    suffixIcon: IconButton(
                      icon: const Icon(Icons.clear),
                      onPressed: () => _ticketCodeController.clear(),
                    ),
                  ),
                ),
                const SizedBox(height: 12),
                ElevatedButton.icon(
                  onPressed: () => _handleGateScan(),
                  icon: const Icon(Icons.verified_user_rounded),
                  label: const Text('KIỂM TRA & MỞ CỔNG', style: TextStyle(fontWeight: FontWeight.w700)),
                  style: ElevatedButton.styleFrom(
                    backgroundColor: const Color(0xFF1D4ED8),
                    foregroundColor: Colors.white,
                    padding: const EdgeInsets.symmetric(vertical: 14),
                    shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
                  ),
                ),
                if (provider.allTickets.isNotEmpty) ...[
                  const SizedBox(height: 12),
                  const Text(
                    'Chọn nhanh mã vé hiện có trên hệ thống để quét thử:',
                    style: TextStyle(fontSize: 12, color: Color(0xFF64748B)),
                  ),
                  const SizedBox(height: 6),
                  Wrap(
                    spacing: 8,
                    runSpacing: 6,
                    children: provider.allTickets.map((t) {
                      return ActionChip(
                        avatar: Icon(
                          t.isCheckedIn ? Icons.check_circle : Icons.qr_code,
                          size: 16,
                          color: t.isCheckedIn ? Colors.green : const Color(0xFF1D4ED8),
                        ),
                        label: Text(t.ticketCode, style: const TextStyle(fontSize: 12, fontWeight: FontWeight.w600)),
                        onPressed: () => _handleGateScan(t.ticketCode),
                      );
                    }).toList(),
                  ),
                ],
              ],
            ),
          ),
        ),
        if (_lastScanResult != null) ...[
          const SizedBox(height: 14),
          Container(
            padding: const EdgeInsets.all(16),
            decoration: BoxDecoration(
              color: _lastScanResult!['success'] == true
                  ? const Color(0xFFDCFCE7)
                  : const Color(0xFFFEE2E2),
              borderRadius: BorderRadius.circular(14),
              border: Border.all(
                color: _lastScanResult!['success'] == true
                    ? const Color(0xFF16A34A)
                    : const Color(0xFFDC2626),
                width: 1.5,
              ),
            ),
            child: Row(
              children: [
                Icon(
                  _lastScanResult!['success'] == true
                      ? Icons.check_circle_rounded
                      : Icons.cancel_rounded,
                  size: 36,
                  color: _lastScanResult!['success'] == true
                      ? const Color(0xFF15803D)
                      : const Color(0xFFDC2626),
                ),
                const SizedBox(width: 12),
                Expanded(
                  child: Text(
                    _lastScanResult!['message'],
                    style: TextStyle(
                      fontWeight: FontWeight.w700,
                      fontSize: 13.5,
                      color: _lastScanResult!['success'] == true
                          ? const Color(0xFF14532D)
                          : const Color(0xFF7F1D1D),
                    ),
                  ),
                ),
              ],
            ),
          ),
        ],
        const SizedBox(height: 18),
        const Text(
          'Nhật ký kiểm soát cổng gần đây',
          style: TextStyle(fontSize: 15, fontWeight: FontWeight.w800),
        ),
        const SizedBox(height: 8),
        if (provider.checkInLogs.isEmpty)
          const Padding(
            padding: EdgeInsets.symmetric(vertical: 24),
            child: Center(
              child: Text('Chưa có lượt quét vé nào tại cổng.', style: TextStyle(color: Color(0xFF64748B))),
            ),
          )
        else
          ...provider.checkInLogs.map((log) {
            return Card(
              margin: const EdgeInsets.only(bottom: 8),
              child: ListTile(
                leading: Icon(
                  log.success ? Icons.login_rounded : Icons.warning_amber_rounded,
                  color: log.success ? const Color(0xFF16A34A) : const Color(0xFFDC2626),
                ),
                title: Text(
                  '${log.ticketCode} • ${log.buyerName}',
                  style: const TextStyle(fontWeight: FontWeight.w700, fontSize: 13.5),
                ),
                subtitle: Text(log.message, style: const TextStyle(fontSize: 12)),
                trailing: Text(
                  timeFormat.format(log.timestamp),
                  style: const TextStyle(fontSize: 11.5, color: Color(0xFF64748B)),
                ),
              ),
            );
          }),
      ],
    );
  }

  Widget _statCard(String label, String value, IconData icon, Color color) {
    return Container(
      padding: const EdgeInsets.all(14),
      decoration: BoxDecoration(
        color: Colors.white,
        borderRadius: BorderRadius.circular(14),
        border: Border.all(color: const Color(0xFFE2E8F0)),
      ),
      child: Row(
        children: [
          Container(
            padding: const EdgeInsets.all(10),
            decoration: BoxDecoration(
              color: color.withValues(alpha: 0.1),
              borderRadius: BorderRadius.circular(10),
            ),
            child: Icon(icon, color: color, size: 22),
          ),
          const SizedBox(width: 10),
          Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(value, style: TextStyle(fontSize: 18, fontWeight: FontWeight.w800, color: color)),
              Text(label, style: const TextStyle(fontSize: 11.5, color: Color(0xFF64748B))),
            ],
          ),
        ],
      ),
    );
  }
}