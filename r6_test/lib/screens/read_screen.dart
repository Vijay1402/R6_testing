import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

class ReadScreen extends StatefulWidget {
  const ReadScreen({super.key});

  @override
  State<ReadScreen> createState() => _ReadScreenState();
}

class _ReadScreenState extends State<ReadScreen> {
  static const platform = MethodChannel('rfid_channel');
  static const stream = EventChannel('rfid_stream');

  @override
  void initState() {
    super.initState();

    stream.receiveBroadcastStream().listen((event) {
      final data = event.toString();

      if (data.startsWith("TAG:")) {
        final parts = data.replaceFirst("TAG:", "").split("|");

        final epc = parts[0];
        final tagData = parts.length > 1 ? parts[1] : "";

        showDialog(
          context: context,
          builder: (_) => AlertDialog(
            title: const Text("Tag Read"),
            content: Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                Text("EPC: $epc"),
                const SizedBox(height: 10),
                Text("Data: $tagData"),
              ],
            ),
          ),
        );
      }
    });
  }

  void startScan() async {
    await platform.invokeMethod('startScan');
  }

  void stopScan() async {
    await platform.invokeMethod('stopScan');
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text("Read Tag")),
      body: Center(
        child: Column(
          children: [
            ElevatedButton(onPressed: startScan, child: const Text("Start Scan")),
            ElevatedButton(onPressed: stopScan, child: const Text("Stop Scan")),
          ],
        ),
      ),
    );
  }
}