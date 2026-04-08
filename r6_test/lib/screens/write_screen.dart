import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

class WriteScreen extends StatefulWidget {
  const WriteScreen({super.key});

  @override
  State<WriteScreen> createState() => _WriteScreenState();
}

class _WriteScreenState extends State<WriteScreen> {
  static const platform = MethodChannel('rfid_channel');
  static const stream = EventChannel('rfid_stream');

  final treeIdController = TextEditingController();
  final farmerController = TextEditingController();
  final healthController = TextEditingController();

  List<String> logs = [];

  @override
  void initState() {
    super.initState();

    stream.receiveBroadcastStream().listen((event) {
      setState(() {
        logs.insert(0, event.toString());
      });
    });
  }

  // 🔥 TEXT → HEX
  String toHex(String input) {
    return input.codeUnits
        .map((e) => e.toRadixString(16).padLeft(2, '0'))
        .join();
  }

  void writeTag() async {
    final treeId = treeIdController.text;
    final farmer = farmerController.text;
    final health = healthController.text;

    final combined = "$treeId|$farmer|$health";

    final hexData = toHex(combined);

    await platform.invokeMethod("prepareWrite", {
      "data": hexData,
    });

    setState(() {
      logs.insert(0, "READY TO WRITE → $combined");
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text("WRITE TAG")),
      body: Column(
        children: [
          TextField(
            controller: treeIdController,
            decoration: const InputDecoration(labelText: "Tree ID"),
          ),
          TextField(
            controller: farmerController,
            decoration: const InputDecoration(labelText: "Farmer Name"),
          ),
          TextField(
            controller: healthController,
            decoration: const InputDecoration(labelText: "Health Status"),
          ),

          const SizedBox(height: 20),

          ElevatedButton(
            onPressed: writeTag,
            child: const Text("WRITE TO TAG"),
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