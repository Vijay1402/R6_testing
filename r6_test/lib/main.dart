import 'package:flutter/material.dart';
import 'screens/device_screen.dart';
import 'screens/write_screen.dart';

void main() {
  runApp(const MyApp());
}

class MyApp extends StatelessWidget {
  const MyApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      home: const DeviceScreen(),
      routes: {
        '/write': (_) => const WriteScreen(),
      },
    );
  }
}