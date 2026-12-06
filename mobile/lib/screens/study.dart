import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../models.dart';
import '../session.dart';
import 'common.dart';

const days = ['monday', 'tuesday', 'wednesday', 'thursday', 'friday'];

class StudyScreen extends StatefulWidget {
  const StudyScreen({super.key});

  @override
  State<StudyScreen> createState() => _StudyScreenState();
}

class _StudyScreenState extends State<StudyScreen> {
  List<StudyBlock> items = [];
  bool loading = true;
  String? error;

  @override
  void initState() {
    super.initState();
    load();
  }

  Future<void> load() async {
    try {
      items = await context.read<Session>().api.study();
      error = null;
    } catch (err) {
      error = err.toString();
    } finally {
      if (mounted) setState(() => loading = false);
    }
  }

  Future<void> add() async {
    final subjects = await context.read<Session>().api.subjects();
    if (!mounted) return;
    if (subjects.isEmpty) {
      await showError(context, 'Add a subject first.');
      return;
    }
    var subjectId = subjects.first.id;
    var day = 'monday';
    final start = TextEditingController(text: '17:00');
    final end = TextEditingController(text: '18:00');
    final focus = TextEditingController();
    final ok = await showDialog<bool>(
      context: context,
      builder: (context) => StatefulBuilder(
        builder: (context, setLocal) => AlertDialog(
          title: const Text('Study block'),
          content: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              DropdownButton<int>(
                value: subjectId,
                isExpanded: true,
                items: [for (final subject in subjects) DropdownMenuItem(value: subject.id, child: Text(subject.name))],
                onChanged: (value) => setLocal(() => subjectId = value ?? subjectId),
              ),
              DropdownButton<String>(
                value: day,
                isExpanded: true,
                items: [for (final value in days) DropdownMenuItem(value: value, child: Text(dayLabel(value)))],
                onChanged: (value) => setLocal(() => day = value ?? day),
              ),
              TextField(controller: start, decoration: const InputDecoration(labelText: 'Start')),
              TextField(controller: end, decoration: const InputDecoration(labelText: 'End')),
              TextField(controller: focus, decoration: const InputDecoration(labelText: 'Focus')),
            ],
          ),
          actions: [
            TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('Cancel')),
            FilledButton(onPressed: () => Navigator.pop(context, true), child: const Text('Add')),
          ],
        ),
      ),
    );
    if (ok != true || !mounted) return;
    final subject = subjects.firstWhere((item) => item.id == subjectId);
    try {
      await context.read<Session>().api.saveStudy({
        'subjectId': subject.id,
        'subjectName': subject.name,
        'color': subject.color,
        'day': day,
        'startTime': start.text,
        'endTime': end.text,
        'focus': focus.text,
        'done': false,
      });
      await load();
    } catch (err) {
      if (mounted) await showError(context, err);
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: LoadView(
        loading: loading,
        error: error,
        child: ListView(
          children: [
            for (final day in days) ...[
              Padding(padding: const EdgeInsets.fromLTRB(16, 16, 16, 4), child: Text(dayLabel(day), style: Theme.of(context).textTheme.titleMedium)),
              for (final block in items.where((item) => item.day == day))
                CheckboxListTile(
                  value: block.done,
                  title: Text('${block.startTime}–${block.endTime} ${block.subjectName}'),
                  subtitle: Text(block.focus),
                  onChanged: (value) async {
                    try {
                      await context.read<Session>().api.saveStudy(block.toJson(done: value == true), id: block.id);
                      await load();
                    } catch (err) {
                      if (context.mounted) await showError(context, err);
                    }
                  },
                ),
            ],
          ],
        ),
      ),
      floatingActionButton: FloatingActionButton(onPressed: add, child: const Icon(Icons.add)),
    );
  }
}
