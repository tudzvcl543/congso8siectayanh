class EventModel {
  final String id;
  String title;
  String category;
  String location;
  DateTime dateTime;
  double price;
  int totalTickets;
  int soldTickets;
  String description;
  String bannerColorHex;
  String gateName;

  EventModel({
    required this.id,
    required this.title,
    required this.category,
    required this.location,
    required this.dateTime,
    required this.price,
    required this.totalTickets,
    required this.soldTickets,
    required this.description,
    required this.bannerColorHex,
    required this.gateName,
  });

  int get remainingTickets => (totalTickets - soldTickets).clamp(0, totalTickets);
  bool get isSoldOut => remainingTickets <= 0;
}
