import 'package:flutter/material.dart';

/// Khung giao diện Mobile-First chuẩn Responsive:
/// Trên màn hình desktop/web rộng sẽ căn giữa như thiết bị di động chuyên nghiệp (maxWidth: 480px)
/// kèm bóng đổ tinh tế, trên điện thoại sẽ tràn toàn màn hình.
class MobileShell extends StatelessWidget {
  final Widget child;
  final PreferredSizeWidget? appBar;
  final Widget? bottomNavigationBar;
  final Widget? floatingActionButton;
  final Color? backgroundColor;

  const MobileShell({
    super.key,
    required this.child,
    this.appBar,
    this.bottomNavigationBar,
    this.floatingActionButton,
    this.backgroundColor,
  });

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: const Color(0xFFE2E8F0),
      body: Center(
        child: Container(
          constraints: const BoxConstraints(maxWidth: 480),
          decoration: BoxDecoration(
            color: backgroundColor ?? const Color(0xFFF8FAFC),
            boxShadow: [
              BoxShadow(
                color: Colors.black.withValues(alpha: 0.10),
                blurRadius: 28,
                offset: const Offset(0, 8),
              ),
            ],
          ),
          child: Scaffold(
            backgroundColor: backgroundColor ?? const Color(0xFFF8FAFC),
            appBar: appBar,
            body: child,
            bottomNavigationBar: bottomNavigationBar,
            floatingActionButton: floatingActionButton,
          ),
        ),
      ),
    );
  }
}
