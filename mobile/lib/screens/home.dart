import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../models.dart';
import '../session.dart';
import 'common.dart';

class HomeScreen extends StatefulWidget {
  const HomeScreen({super.key});

  @override
  State<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends State<HomeScreen> {
  Dashboard? data;
  String? error;
  bool loading = true;

  @override
  void initState() {
    super.initState();
    load();
  }

  Future<void> load() async {
    setState(() => loading = true);
    try {
      data = await context.read<Session>().api.dashboard();
      error = null;
    } catch (err) {
      error = err.toString();
    } finally {
      if (mounted) setState(() => loading = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final user = context.watch<Session>().user!;
    return LoadView(
      loading: loading,
      error: error,
      child: RefreshIndicator(
        onRefresh: load,
        child: ListView(
          padding: const EdgeInsets.all(16),
          children: [
            Text('Good day, ${user.name.split(' ').first}.', style: Theme.of(context).textTheme.headlineSmall),
            Text(data == null ? '' : '${data!.focusLabel} · ${data!.discussions} open discussions'),
            const SizedBox(height: 16),
            Text('Classes', style: Theme.of(context).textTheme.titleMedium),
            if (data != null && data!.periods.isEmpty) const Text('Nothing on the board.'),
            for (final period in data?.periods ?? [])
              ListTile(
                leading: CircleAvatar(backgroundColor: parseColor(period.color), radius: 8),
                title: Text('${period.subject} · ${period.className}'),
                subtitle: Text('${period.startTime}–${period.endTime} · ${period.room}'),
              ),
            const SizedBox(height: 8),
            Text('Meetings', style: Theme.of(context).textTheme.titleMedium),
            if (data != null && data!.meetings.isEmpty) const Text('No meetings booked.'),
            for (final meeting in data?.meetings ?? [])
              ListTile(
                title: Text('${meeting.teacherName} with ${meeting.studentName}'),
                subtitle: Text('${meeting.startsAt.replaceFirst('T', ' ')} · ${meeting.status}'),
              ),
            if (user.role == 'STUDENT') ...[
              const SizedBox(height: 8),
              Text('Study', style: Theme.of(context).textTheme.titleMedium),
              for (final block in data?.study ?? [])
                ListTile(
                  title: Text(block.subjectName),
                  subtitle: Text('${dayLabel(block.day)} ${block.startTime}–${block.endTime}'),
                ),
            ],
          ],
        ),
      ),
    );
  }
}
