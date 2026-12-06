import 'package:flutter/material.dart';

import '../theme.dart';

Color parseColor(String hex) {
  final value = hex.replaceAll('#', '');
  if (value.length != 6) return leaf;
  return Color(int.parse('FF$value', radix: 16));
}

class LoadView extends StatelessWidget {
  const LoadView({super.key, required this.loading, this.error, required this.child});
  final bool loading;
  final String? error;
  final Widget child;

  @override
  Widget build(BuildContext context) {
    if (loading) return const Center(child: CircularProgressIndicator());
    if (error != null) {
      return Center(child: Padding(padding: const EdgeInsets.all(24), child: Text(error!, textAlign: TextAlign.center)));
    }
    return child;
  }
}

Future<void> showError(BuildContext context, Object error) {
  return showDialog(
    context: context,
    builder: (context) => AlertDialog(
      title: const Text('Could not save'),
      content: Text(error.toString()),
      actions: [TextButton(onPressed: () => Navigator.pop(context), child: const Text('Close'))],
    ),
  );
}
