import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../models.dart';
import '../session.dart';
import 'common.dart';

class MeetingsScreen extends StatefulWidget {
  const MeetingsScreen({super.key});

  @override
  State<MeetingsScreen> createState() => _MeetingsScreenState();
}

class _MeetingsScreenState extends State<MeetingsScreen> {
  List<Meeting> items = [];
  bool loading = true;
  String? error;

  @override
  void initState() {
    super.initState();
    load();
  }

  Future<void> load() async {
    try {
      items = await context.read<Session>().api.meetings();
      error = null;
    } catch (err) {
      error = err.toString();
    } finally {
      if (mounted) setState(() => loading = false);
    }
  }

  Future<void> book() async {
    final people = await context.read<Session>().api.directory();
    if (!mounted) return;
    final students = people.where((person) => person.role == 'STUDENT').toList();
    if (students.isEmpty) return;
    var studentId = students.first.id;
    final when = TextEditingController(text: '2026-12-15T16:00');
    final agenda = TextEditingController();
    final room = TextEditingController(text: 'Staff room');
    final ok = await showDialog<bool>(
      context: context,
      builder: (context) => StatefulBuilder(
        builder: (context, setLocal) => AlertDialog(
          title: const Text('Book a meeting'),
          content: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              DropdownButton<int>(
                value: studentId,
                isExpanded: true,
                items: [for (final student in students) DropdownMenuItem(value: student.id, child: Text(student.name))],
                onChanged: (value) => setLocal(() => studentId = value ?? studentId),
              ),
              TextField(controller: when, decoration: const InputDecoration(labelText: 'When (2026-12-15T16:00)')),
              TextField(controller: room, decoration: const InputDecoration(labelText: 'Room')),
              TextField(controller: agenda, decoration: const InputDecoration(labelText: 'Agenda')),
            ],
          ),
          actions: [
            TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('Cancel')),
            FilledButton(onPressed: () => Navigator.pop(context, true), child: const Text('Book')),
          ],
        ),
      ),
    );
    if (ok != true || !mounted) return;
    try {
      await context.read<Session>().api.bookMeeting({
        'studentId': studentId,
        'startsAt': when.text,
        'durationMin': 20,
        'room': room.text,
        'agenda': agenda.text,
      });
      await load();
    } catch (err) {
      if (mounted) await showError(context, err);
    }
  }

  @override
  Widget build(BuildContext context) {
    final user = context.watch<Session>().user!;
    return Scaffold(
      body: LoadView(
        loading: loading,
        error: error,
        child: ListView(
          padding: const EdgeInsets.all(12),
          children: [
            for (final meeting in items)
              Card(
                child: Padding(
                  padding: const EdgeInsets.all(12),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text('${meeting.teacherName} · ${meeting.studentName}', style: Theme.of(context).textTheme.titleMedium),
                      Text('${meeting.startsAt.replaceFirst('T', ' ')} · ${meeting.room} · ${meeting.status}'),
                      if (meeting.agenda.isNotEmpty) Text(meeting.agenda),
                      if (meeting.parentNote.isNotEmpty) Text('Parent: ${meeting.parentNote}'),
                      if (meeting.notes.isNotEmpty) Text('Teacher: ${meeting.notes}'),
                      if (user.role == 'PARENT' && meeting.status == 'SCHEDULED')
                        TextButton(
                          onPressed: () async {
                            final note = TextEditingController(text: meeting.parentNote);
                            final ok = await showDialog<bool>(
                              context: context,
                              builder: (context) => AlertDialog(
                                title: const Text('Note for the teacher'),
                                content: TextField(controller: note, maxLines: 3),
                                actions: [
                                  TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('Cancel')),
                                  FilledButton(onPressed: () => Navigator.pop(context, true), child: const Text('Save')),
                                ],
                              ),
                            );
                            if (ok == true && context.mounted) {
                              await context.read<Session>().api.patchMeeting(meeting.id, {'parentNote': note.text});
                              await load();
                            }
                          },
                          child: const Text('Add a note'),
                        ),
                      if (user.role == 'TEACHER' && user.id == meeting.teacherId)
                        Wrap(
                          children: [
                            for (final status in ['SCHEDULED', 'DONE', 'CANCELLED'])
                              TextButton(
                                onPressed: () async {
                                  await context.read<Session>().api.patchMeeting(meeting.id, {'status': status});
                                  await load();
                                },
                                child: Text(status),
                              ),
                          ],
                        ),
                    ],
                  ),
                ),
              ),
          ],
        ),
      ),
      floatingActionButton: user.role == 'TEACHER' ? FloatingActionButton(onPressed: book, child: const Icon(Icons.add)) : null,
    );
  }
}
