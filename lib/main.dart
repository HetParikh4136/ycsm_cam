import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

void main() {
  runApp(const MyApp());
}

class MyApp extends StatelessWidget {
  const MyApp({super.key});

  @override
  Widget build(BuildContext context) {
    return const MaterialApp(
      debugShowCheckedModeBanner: false,
      home: CameraScreen(),
    );
  }
}

class CameraScreen extends StatefulWidget {
  const CameraScreen({super.key});

  @override
  State<CameraScreen> createState() => _CameraScreenState();
}

class _CameraScreenState extends State<CameraScreen> {
  static const platform = MethodChannel('advanced_camera');

  double iso = 400;
  double shutter = 10000000; // nanoseconds
  double focus = 0;

  Future<void> setFocus(double value) async {
    await platform.invokeMethod('setFocus', value);
  }

  Future<void> setISO(double value) async {
    await platform.invokeMethod('setISO', value.toInt());
  }

  Future<void> setShutter(double value) async {
    await platform.invokeMethod('setShutter', value.toInt());
  }

  Future<void> capture() async {
    await platform.invokeMethod('capturePhoto');
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: Colors.black,
      body: SafeArea(
        child: Column(
          children: [
            // Preview takes remaining space
            Expanded(child: AndroidView(viewType: 'camera_preview')),

            // Bottom control panel
            Container(
              color: Colors.black.withOpacity(0.8),
              padding: const EdgeInsets.all(16),
              child: Column(
                mainAxisSize: MainAxisSize.min, // IMPORTANT
                children: [
                  const Text("ISO", style: TextStyle(color: Colors.white)),
                  Slider(
                    min: 100,
                    max: 19200,
                    value: iso,
                    onChanged: (value) {
                      setState(() => iso = value);
                      setISO(value);
                    },
                  ),

                  const Text("Shutter", style: TextStyle(color: Colors.white)),
                  Slider(
                    min: 100000,
                    max: 400000000,
                    value: shutter,
                    onChanged: (value) {
                      setState(() => shutter = value);
                      setShutter(value);
                    },
                  ),

                  const Text("Focus", style: TextStyle(color: Colors.white)),
                  Slider(
                    min: 0,
                    max: 10,
                    value: focus,
                    onChanged: (value) {
                      setState(() => focus = value);
                      setFocus(value);
                    },
                  ),

                  const SizedBox(height: 10),

                  ElevatedButton(
                    onPressed: capture,
                    child: const Text("Capture"),
                  ),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }
}
