import 'package:flutter_test/flutter_test.dart';
import 'package:event_ticket_gate_app/main.dart';

void main() {
  testWidgets('EventGateApp builds successfully', (tester) async {
    await tester.pumpWidget(const EventGateApp());
    await tester.pump();
    expect(find.byType(EventGateApp), findsOneWidget);
  });
}
