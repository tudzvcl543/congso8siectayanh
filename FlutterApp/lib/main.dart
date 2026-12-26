import 'demo.dart' as online;
import 'package:flutter/material.dart';
import 'package:google_fonts/google_fonts.dart';
import 'package:provider/provider.dart';
import 'providers/app_provider.dart';
import 'screens/admin/admin_dashboard_screen.dart';
import 'screens/auth/login_screen.dart';
import 'screens/user/user_home_screen.dart';

void main() => online.main();

void offlinePreview() {
  runApp(
    ChangeNotifierProvider(
      create: (_) => AppProvider(),
      child: const EventGateApp(),
    ),
  );
}

class EventGateApp extends StatelessWidget {
  const EventGateApp({super.key});

  @override
  Widget build(BuildContext context) {
    final baseTheme = ThemeData(
      useMaterial3: true,
      colorSchemeSeed: const Color(0xFF1D4ED8),
    );

    return MaterialApp(
      title: 'EventGate Pro - Kiểm Soát Vé & Cổng Sự Kiện',
      debugShowCheckedModeBanner: false,
      theme: baseTheme.copyWith(
        textTheme: GoogleFonts.beVietnamProTextTheme(baseTheme.textTheme),
      ),
      home: Consumer<AppProvider>(
        builder: (context, provider, _) {
          final user = provider.currentUser;
          if (user == null) {
            return const LoginScreen();
          }
          if (user.isAdmin) {
            return const AdminDashboardScreen();
          }
          return const UserHomeScreen();
        },
      ),
    );
  }
}