import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

class DeviceScreen extends StatefulWidget {
  const DeviceScreen({super.key});

  @override
  State<DeviceScreen> createState() => _DeviceScreenState();
}

class _DeviceScreenState extends State<DeviceScreen> {
  static const platform = MethodChannel('rfid_channel');
  static const stream = EventChannel('rfid_stream');

  List<String> logs = [];
  List<Map<String, String>> devices = [];

  @override
  void initState() {
    super.initState();

    stream.receiveBroadcastStream().listen((event) {
      final msg = event.toString();

      setState(() {
        logs.insert(0, msg);

        // Parse devices
        if (msg.startsWith("DEVICE:")) {
          final parts = msg.replaceFirst("DEVICE:", "").split("|");

          devices.add({
            "name": parts[0],
            "address": parts[1],
          });
        }
      });
    });
  }

  void scanDevices() async {
    devices.clear();
    await platform.invokeMethod("scanDevices");
  }

  void connect(String address) async {
    await platform.invokeMethod("connectDevice", {"address": address});
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text("RFID DEVICE")),
      body: Column(
        children: [
          ElevatedButton(
            onPressed: () async {
              await platform.invokeMethod("scanFullMemory");
            },
            child: Text("SCAN FULL MEMORY"),
          ),
          ElevatedButton(
            onPressed: () async {
              await platform.invokeMethod("startSingleRead");
            },
            child: Text("START SINGLE READ MODE"),
          ),
          ElevatedButton(
            onPressed: () {
              Navigator.pushNamed(context, '/write');
            },
            child: Text("GO TO WRITE SCREEN"),
          ),
          ElevatedButton(
            onPressed: scanDevices,
            child: const Text("SCAN DEVICES"),
          ),

          const SizedBox(height: 10),

          const Text("Devices:"),

          Expanded(
            child: ListView.builder(
              itemCount: devices.length,
              itemBuilder: (context, index) {
                final device = devices[index];

                return ListTile(
                  title: Text(device["name"]!),
                  subtitle: Text(device["address"]!),
                  onTap: () => connect(device["address"]!),
                );
              },
            ),
          ),

          const Divider(),

          const Text("Logs:"),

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