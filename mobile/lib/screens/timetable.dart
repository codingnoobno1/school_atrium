import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../models.dart';
import '../session.dart';
import 'common.dart';
import 'study.dart';

class TimetableScreen extends StatefulWidget {
  const TimetableScreen({super.key});

  @override
  State<TimetableScreen> createState() => _TimetableScreenState();
}

class _TimetableScreenState extends State<TimetableScreen> {
  List<Period> items = [];
  bool loading = true;
  String? error;

  @override
  void initState() {
    super.initState();
    load();
  }

  Future<void> load() async {
    try {
      items = await context.read<Session>().api.periods();
      error = null;
    } catch (err) {
      error = err.toString();
    } finally {
      if (mounted) setState(() => loading = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final me = context.watch<Session>().user!.id;
    return LoadView(
      loading: loading,
      error: error,
      child: ListView(
        children: [
          for (final day in days) ...[
            Padding(padding: const EdgeInsets.fromLTRB(16, 16, 16, 4), child: Text(dayLabel(day), style: Theme.of(context).textTheme.titleMedium)),
            for (final period in items.where((item) => item.day == day))
              ListTile(
                leading: CircleAvatar(backgroundColor: parseColor(period.color), radius: 8),
                title: Text('${period.startTime}–${period.endTime}  ${period.subject}'),
                subtitle: Text('${period.className} · ${period.room} · ${period.teacherName}${period.teacherId == me ? ' · yours' : ''}'),
              ),
          ],
        ],
      ),
    );
  }
}
