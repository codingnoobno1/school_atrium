import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../models.dart';
import '../session.dart';
import 'common.dart';

const swatches = ['#1f6b4a', '#0f6e8c', '#9a4d1c', '#6b3f86', '#8a3d4b', '#3f5c45'];

class SubjectsScreen extends StatefulWidget {
  const SubjectsScreen({super.key});

  @override
  State<SubjectsScreen> createState() => _SubjectsScreenState();
}

class _SubjectsScreenState extends State<SubjectsScreen> {
  List<Subject> items = [];
  bool loading = true;
  String? error;

  @override
  void initState() {
    super.initState();
    load();
  }

  Future<void> load() async {
    try {
      items = await context.read<Session>().api.subjects();
      error = null;
    } catch (err) {
      error = err.toString();
    } finally {
      if (mounted) setState(() => loading = false);
    }
  }

  Future<void> edit([Subject? subject]) async {
    final user = context.read<Session>().user!;
    if (user.role == 'PARENT') return;
    final name = TextEditingController(text: subject?.name ?? '');
    final code = TextEditingController(text: subject?.code ?? '');
    var color = subject?.color ?? swatches.first;
    final saved = await showDialog<bool>(
      context: context,
      builder: (context) => StatefulBuilder(
        builder: (context, setLocal) => AlertDialog(
          title: Text(subject == null ? 'New subject' : 'Rename subject'),
          content: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              TextField(controller: name, decoration: const InputDecoration(labelText: 'Name')),
              TextField(controller: code, decoration: const InputDecoration(labelText: 'Code')),
              const SizedBox(height: 8),
              Wrap(
                spacing: 8,
                children: [
                  for (final swatch in swatches)
                    GestureDetector(
                      onTap: () => setLocal(() => color = swatch),
                      child: CircleAvatar(
                        radius: 14,
                        backgroundColor: parseColor(swatch),
                        child: color == swatch ? const Icon(Icons.check, size: 14, color: Colors.white) : null,
                      ),
                    ),
                ],
              ),
            ],
          ),
          actions: [
            TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('Cancel')),
            FilledButton(onPressed: () => Navigator.pop(context, true), child: const Text('Save')),
          ],
        ),
      ),
    );
    if (saved != true || !mounted) return;
    try {
      await context.read<Session>().api.saveSubject(id: subject?.id, name: name.text, code: code.text, color: color);
      await load();
    } catch (err) {
      if (mounted) await showError(context, err);
    }
  }

  @override
  Widget build(BuildContext context) {
    final canWrite = context.watch<Session>().user!.role != 'PARENT';
    return Scaffold(
      body: LoadView(
        loading: loading,
        error: error,
        child: ListView(
          children: [
            for (final subject in items)
              ListTile(
                leading: CircleAvatar(backgroundColor: parseColor(subject.color), radius: 10),
                title: Text(subject.name),
                subtitle: Text(subject.code),
                trailing: canWrite
                    ? IconButton(
                        icon: const Icon(Icons.delete_outline),
                        onPressed: () async {
                          try {
                            await context.read<Session>().api.deleteSubject(subject.id);
                            await load();
                          } catch (err) {
                            if (context.mounted) await showError(context, err);
                          }
                        },
                      )
                    : null,
                onTap: canWrite ? () => edit(subject) : null,
              ),
            if (!loading && items.isEmpty) const Padding(padding: EdgeInsets.all(24), child: Text('No subjects yet.')),
          ],
        ),
      ),
      floatingActionButton: canWrite ? FloatingActionButton(onPressed: () => edit(), child: const Icon(Icons.add)) : null,
    );
  }
}
