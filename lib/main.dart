import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

void main() {
  runApp(const AutoBridgeApp());
}

class AutoBridgeApp extends StatelessWidget {
  const AutoBridgeApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Auto Bridge',
      theme: ThemeData(
        colorScheme: ColorScheme.fromSeed(
          seedColor: Colors.teal,
          brightness: Brightness.dark,
        ),
        useMaterial3: true,
      ),
      home: const TestDashboard(),
    );
  }
}

class TestDashboard extends StatefulWidget {
  const TestDashboard({super.key});

  @override
  State<TestDashboard> createState() => _TestDashboardState();
}

class _TestDashboardState extends State<TestDashboard> {
  static const _channel = MethodChannel('com.example.auto_bridge/appfunctions');
  String _result = 'Tap a button to test an AppFunction';
  bool _loading = false;

  Future<void> _execute(String functionId, Map<String, dynamic> params) async {
    setState(() {
      _loading = true;
      _result = 'Calling $functionId...';
    });
    try {
      final response = await _channel.invokeMethod('executeFunction', {
        'functionId': functionId,
        'params': params,
      });
      setState(() {
        _result = _formatResponse(response);
      });
    } on PlatformException catch (e) {
      setState(() {
        _result = 'Error: ${e.message}\n\n${e.details}';
      });
    } finally {
      setState(() => _loading = false);
    }
  }

  String _formatResponse(dynamic response) {
    if (response is Map) {
      final buffer = StringBuffer();
      for (final entry in response.entries) {
        final value = entry.value;
        if (value is List) {
          buffer.writeln('${entry.key}:');
          for (final item in value) {
            if (item is Map) {
              for (final e in item.entries) {
                buffer.writeln('  ${e.key}: ${e.value}');
              }
              buffer.writeln('  ---');
            } else {
              buffer.writeln('  $item');
            }
          }
        } else {
          buffer.writeln('${entry.key}: $value');
        }
      }
      return buffer.toString().trimRight();
    }
    return response.toString();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Auto Bridge — Test Harness')),
      body: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            const Text(
              'AppFunction Tests',
              style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
            ),
            const SizedBox(height: 12),
            _TestButton(
              icon: Icons.search,
              label: 'Get Ticket Status (PROJ-123)',
              onPressed: () => _execute(
                'com.example.auto_bridge.GetJiraTicketStatusImpl#getJiraTicketStatus',
                {'ticketKey': 'PROJ-123'},
              ),
            ),
            const SizedBox(height: 8),
            _TestButton(
              icon: Icons.list,
              label: 'Get My Jira Tickets',
              onPressed: () => _execute(
                'com.example.auto_bridge.GetMyJiraTicketsImpl#getMyJiraTickets',
                {},
              ),
            ),
            const SizedBox(height: 8),
            _TestButton(
              icon: Icons.lightbulb,
              label: 'Toggle Living Room Lights ON',
              onPressed: () => _execute(
                'com.example.auto_bridge.ToggleSmartHomeDeviceImpl#toggleSmartHomeDevice',
                {'deviceName': 'living room lights', 'turnOn': true},
              ),
            ),
            const SizedBox(height: 24),
            const Text(
              'Response',
              style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
            ),
            const SizedBox(height: 8),
            Expanded(
              child: Container(
                padding: const EdgeInsets.all(12),
                decoration: BoxDecoration(
                  color: Theme.of(context).colorScheme.surfaceContainerHighest,
                  borderRadius: BorderRadius.circular(12),
                ),
                child: _loading
                    ? const Center(child: CircularProgressIndicator())
                    : SingleChildScrollView(
                        child: Text(
                          _result,
                          style: const TextStyle(
                            fontFamily: 'monospace',
                            fontSize: 14,
                          ),
                        ),
                      ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _TestButton extends StatelessWidget {
  final IconData icon;
  final String label;
  final VoidCallback onPressed;

  const _TestButton({
    required this.icon,
    required this.label,
    required this.onPressed,
  });

  @override
  Widget build(BuildContext context) {
    return FilledButton.icon(
      onPressed: onPressed,
      icon: Icon(icon),
      label: Text(label),
      style: FilledButton.styleFrom(
        padding: const EdgeInsets.symmetric(vertical: 14, horizontal: 16),
        alignment: Alignment.centerLeft,
      ),
    );
  }
}
