import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

class DebugScanScreen extends StatefulWidget {
  const DebugScanScreen({super.key});

  @override
  State<DebugScanScreen> createState() => _DebugScanScreenState();
}

class _DebugScanScreenState extends State<DebugScanScreen> {
  static const stream = EventChannel('rfid_stream');

  List<String> logs = [];

  @override
void initState() {
  super.initState();

  stream.receiveBroadcastStream().listen((event) {
    final data = event.toString();

    setState(() {
      logs.insert(0, data);
    });
  });
}

  void addLog(String msg) {
    setState(() {
      logs.insert(0, msg);
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text("RFID DEBUG")),
      body: Column(
        children: [
          const SizedBox(height: 10),
          const Text(
            "Press RFID trigger button to scan",
            style: TextStyle(fontSize: 16),
          ),
          const Divider(),
          Expanded(
            child: ListView.builder(
              itemCount: logs.length,
              itemBuilder: (context, index) {
                return ListTile(
                  title: Text(logs[index]),
                );
              },
            ),
          )
        ],
      ),
    );
  }
}