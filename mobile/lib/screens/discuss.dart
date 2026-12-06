import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../models.dart';
import '../session.dart';
import 'common.dart';

class DiscussScreen extends StatefulWidget {
  const DiscussScreen({super.key});

  @override
  State<DiscussScreen> createState() => _DiscussScreenState();
}

class _DiscussScreenState extends State<DiscussScreen> {
  List<Discussion> items = [];
  bool loading = true;
  String? error;

  @override
  void initState() {
    super.initState();
    load();
  }

  Future<void> load() async {
    try {
      items = await context.read<Session>().api.discussions();
      error = null;
    } catch (err) {
      error = err.toString();
    } finally {
      if (mounted) setState(() => loading = false);
    }
  }

  Future<void> create() async {
    final classes = await context.read<Session>().api.classes();
    if (!mounted) return;
    if (classes.isEmpty) {
      await showError(context, 'Add a class before opening a discussion.');
      return;
    }
    final title = TextEditingController();
    final topic = TextEditingController();
    var classId = classes.first.id;
    final ok = await showDialog<bool>(
      context: context,
      builder: (context) => StatefulBuilder(
        builder: (context, setLocal) => AlertDialog(
          title: const Text('New discussion'),
          content: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              DropdownButton<int>(
                value: classId,
                isExpanded: true,
                items: [for (final room in classes) DropdownMenuItem(value: room.id, child: Text(room.name))],
                onChanged: (value) => setLocal(() => classId = value ?? classId),
              ),
              TextField(controller: title, decoration: const InputDecoration(labelText: 'Title')),
              TextField(controller: topic, decoration: const InputDecoration(labelText: 'What is it about')),
            ],
          ),
          actions: [
            TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('Cancel')),
            FilledButton(onPressed: () => Navigator.pop(context, true), child: const Text('Open')),
          ],
        ),
      ),
    );
    if (ok != true || !mounted) return;
    try {
      final room = await context.read<Session>().api.createDiscussion(title: title.text, topic: topic.text, classId: classId);
      await load();
      if (!mounted) return;
      await Navigator.push(context, MaterialPageRoute(builder: (_) => ThreadScreen(discussion: room)));
    } catch (err) {
      if (mounted) await showError(context, err);
    }
  }

  @override
  Widget build(BuildContext context) {
    final teacher = context.watch<Session>().user!.role == 'TEACHER';
    return Scaffold(
      body: LoadView(
        loading: loading,
        error: error,
        child: ListView(
          children: [
            for (final room in items)
              ListTile(
                title: Text(room.title),
                subtitle: Text('${room.className ?? ''} · ${room.messageCount} messages'),
                onTap: () => Navigator.push(context, MaterialPageRoute(builder: (_) => ThreadScreen(discussion: room))),
              ),
          ],
        ),
      ),
      floatingActionButton: teacher ? FloatingActionButton(onPressed: create, child: const Icon(Icons.add)) : null,
    );
  }
}

class ThreadScreen extends StatefulWidget {
  const ThreadScreen({super.key, required this.discussion});
  final Discussion discussion;

  @override
  State<ThreadScreen> createState() => _ThreadScreenState();
}

class _ThreadScreenState extends State<ThreadScreen> {
  List<ChatMessage> messages = [];
  final draft = TextEditingController();
  bool loading = true;

  @override
  void initState() {
    super.initState();
    load();
  }

  Future<void> load() async {
    messages = await context.read<Session>().api.messages(widget.discussion.id);
    if (mounted) setState(() => loading = false);
  }

  Future<void> send() async {
    final text = draft.text.trim();
    if (text.isEmpty) return;
    draft.clear();
    try {
      await context.read<Session>().api.postMessage(widget.discussion.id, text);
      await load();
    } catch (err) {
      if (mounted) await showError(context, err);
    }
  }

  @override
  void dispose() {
    draft.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final me = context.watch<Session>().user!.id;
    return Scaffold(
      appBar: AppBar(title: Text(widget.discussion.title)),
      body: Column(
        children: [
          Expanded(
            child: loading
                ? const Center(child: CircularProgressIndicator())
                : ListView(
                    padding: const EdgeInsets.all(12),
                    children: [
                      for (final message in messages)
                        Align(
                          alignment: message.authorId == me ? Alignment.centerRight : Alignment.centerLeft,
                          child: Container(
                            margin: const EdgeInsets.only(bottom: 8),
                            padding: const EdgeInsets.all(10),
                            constraints: const BoxConstraints(maxWidth: 320),
                            decoration: BoxDecoration(
                              color: message.authorId == me ? const Color(0xFF1C6B4A) : Colors.white,
                              borderRadius: BorderRadius.circular(12),
                            ),
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Text(message.authorName, style: TextStyle(fontSize: 12, color: message.authorId == me ? const Color(0xFFD7EDE3) : Colors.black54)),
                                Text(message.body, style: TextStyle(color: message.authorId == me ? Colors.white : Colors.black87)),
                              ],
                            ),
                          ),
                        ),
                    ],
                  ),
          ),
          Padding(
            padding: const EdgeInsets.all(8),
            child: Row(
              children: [
                Expanded(child: TextField(controller: draft, decoration: const InputDecoration(hintText: 'Write to the class'))),
                IconButton(onPressed: send, icon: const Icon(Icons.send)),
              ],
            ),
          ),
        ],
      ),
    );
  }
}
