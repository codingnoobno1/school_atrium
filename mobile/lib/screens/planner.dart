import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../models.dart';
import '../session.dart';
import 'common.dart';
import 'study.dart';

class PlannerScreen extends StatefulWidget {
  const PlannerScreen({super.key});

  @override
  State<PlannerScreen> createState() => _PlannerScreenState();
}

class _PlannerScreenState extends State<PlannerScreen> {
  List<Period> items = [];
  List<SchoolClass> classes = [];
  bool loading = true;
  String? error;

  @override
  void initState() {
    super.initState();
    load();
  }

  Future<void> load() async {
    try {
      final api = context.read<Session>().api;
      items = await api.periods();
      classes = await api.classes();
      error = null;
    } catch (err) {
      error = err.toString();
    } finally {
      if (mounted) setState(() => loading = false);
    }
  }

  Future<void> add() async {
    if (classes.isEmpty) return;
    var classId = classes.first.id;
    var day = 'monday';
    final subject = TextEditingController(text: 'Mathematics');
    final start = TextEditingController(text: '08:30');
    final end = TextEditingController(text: '09:15');
    final room = TextEditingController(text: 'Room 12');
    final ok = await showDialog<bool>(
      context: context,
      builder: (context) => StatefulBuilder(
        builder: (context, setLocal) => AlertDialog(
          title: const Text('Place a period'),
          content: SingleChildScrollView(
            child: Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                DropdownButton<int>(
                  value: classId,
                  isExpanded: true,
                  items: [for (final room in classes) DropdownMenuItem(value: room.id, child: Text(room.name))],
                  onChanged: (value) => setLocal(() => classId = value ?? classId),
                ),
                TextField(controller: subject, decoration: const InputDecoration(labelText: 'Subject')),
                DropdownButton<String>(
                  value: day,
                  isExpanded: true,
                  items: [for (final value in days) DropdownMenuItem(value: value, child: Text(dayLabel(value)))],
                  onChanged: (value) => setLocal(() => day = value ?? day),
                ),
                TextField(controller: start, decoration: const InputDecoration(labelText: 'Start')),
                TextField(controller: end, decoration: const InputDecoration(labelText: 'End')),
                TextField(controller: room, decoration: const InputDecoration(labelText: 'Room')),
              ],
            ),
          ),
          actions: [
            TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('Cancel')),
            FilledButton(onPressed: () => Navigator.pop(context, true), child: const Text('Place')),
          ],
        ),
      ),
    );
    if (ok != true || !mounted) return;
    try {
      await context.read<Session>().api.savePeriod({
        'classId': classId,
        'subject': subject.text,
        'day': day,
        'startTime': start.text,
        'endTime': end.text,
        'room': room.text,
        'color': '#1f6b4a',
      });
      await load();
    } catch (err) {
      if (mounted) await showError(context, err);
    }
  }

  @override
  Widget build(BuildContext context) {
    final me = context.watch<Session>().user!.id;
    return Scaffold(
      body: LoadView(
        loading: loading,
        error: error,
        child: ListView(
          children: [
            const Padding(padding: EdgeInsets.all(16), child: Text('White space on the timetable is a free period. Your own lessons are marked.')),
            for (final period in items.where((item) => item.teacherId == me))
              ListTile(
                title: Text('${dayLabel(period.day)} ${period.startTime} ${period.subject}'),
                subtitle: Text('${period.className} · ${period.room}'),
                trailing: IconButton(
                  icon: const Icon(Icons.delete_outline),
                  onPressed: () async {
                    await context.read<Session>().api.deletePeriod(period.id);
                    await load();
                  },
                ),
              ),
          ],
        ),
      ),
      floatingActionButton: FloatingActionButton(onPressed: add, child: const Icon(Icons.add)),
    );
  }
}
