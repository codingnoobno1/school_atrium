import 'dart:convert';

import 'package:flutter/material.dart';
import 'package:flutter_quill/flutter_quill.dart';
import 'package:provider/provider.dart';

import '../models.dart';
import '../session.dart';
import 'common.dart';

class NotesScreen extends StatefulWidget {
  const NotesScreen({super.key});

  @override
  State<NotesScreen> createState() => _NotesScreenState();
}

class _NotesScreenState extends State<NotesScreen> {
  List<Note> items = [];
  bool loading = true;
  String? error;

  @override
  void initState() {
    super.initState();
    load();
  }

  Future<void> load() async {
    try {
      items = await context.read<Session>().api.notes();
      error = null;
    } catch (err) {
      error = err.toString();
    } finally {
      if (mounted) setState(() => loading = false);
    }
  }

  Future<void> create() async {
    final title = TextEditingController();
    final ok = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('New note'),
        content: TextField(controller: title, decoration: const InputDecoration(labelText: 'Title')),
        actions: [
          TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('Cancel')),
          FilledButton(onPressed: () => Navigator.pop(context, true), child: const Text('Create')),
        ],
      ),
    );
    if (ok != true || !mounted) return;
    try {
      final note = await context.read<Session>().api.saveNote(title: title.text, content: jsonEncode([
            {'insert': '\n'}
          ]));
      await load();
      if (!mounted) return;
      await Navigator.push(context, MaterialPageRoute(builder: (_) => NoteEditor(note: note)));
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
          children: [
            for (final note in items)
              ListTile(
                title: Text(note.title),
                subtitle: Text('${note.subjectName ?? 'Unfiled'} · ${note.shared ? 'shared with ${note.className}' : 'private'}'),
                onTap: () async {
                  await Navigator.push(context, MaterialPageRoute(builder: (_) => NoteEditor(note: note)));
                  await load();
                },
              ),
            if (!loading && items.isEmpty) const Padding(padding: EdgeInsets.all(24), child: Text('No notes yet.')),
          ],
        ),
      ),
      floatingActionButton: user.role == 'PARENT' ? null : FloatingActionButton(onPressed: create, child: const Icon(Icons.add)),
    );
  }
}

class NoteEditor extends StatefulWidget {
  const NoteEditor({super.key, required this.note});
  final Note note;

  @override
  State<NoteEditor> createState() => _NoteEditorState();
}

class _NoteEditorState extends State<NoteEditor> {
  late QuillController controller;
  late TextEditingController title;
  late Note note;
  List<Subject> subjects = [];
  List<SchoolClass> classes = [];
  bool saving = false;

  @override
  void initState() {
    super.initState();
    note = widget.note;
    title = TextEditingController(text: note.title);
    controller = QuillController(
      document: readDocument(note.content),
      selection: const TextSelection.collapsed(offset: 0),
      readOnly: !canEdit,
    );
    loadLookups();
  }

  bool get canEdit {
    final user = context.read<Session>().user!;
    return user.role != 'PARENT' && user.id == note.authorId;
  }

  Document readDocument(String content) {
    try {
      final data = jsonDecode(content);
      if (data is List && data.isNotEmpty) return Document.fromJson(data);
    } catch (_) {}
    return Document();
  }

  Future<void> loadLookups() async {
    final api = context.read<Session>().api;
    final user = context.read<Session>().user!;
    try {
      subjects = await api.subjects();
      if (user.role == 'TEACHER') classes = await api.classes();
      if (mounted) setState(() {});
    } catch (_) {}
  }

  Future<void> save() async {
    setState(() => saving = true);
    try {
      final content = jsonEncode(controller.document.toDelta().toJson());
      note = await context.read<Session>().api.saveNote(
            id: note.id,
            title: title.text,
            content: content,
            subjectId: note.subjectId,
          );
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('Note saved')));
      }
    } catch (err) {
      if (mounted) await showError(context, err);
    } finally {
      if (mounted) setState(() => saving = false);
    }
  }

  Future<void> share() async {
    if (classes.isEmpty) return;
    var classId = note.classId ?? classes.first.id;
    final ok = await showDialog<bool>(
      context: context,
      builder: (context) => StatefulBuilder(
        builder: (context, setLocal) => AlertDialog(
          title: const Text('Share with a class'),
          content: DropdownButton<int>(
            value: classId,
            isExpanded: true,
            items: [for (final room in classes) DropdownMenuItem(value: room.id, child: Text(room.name))],
            onChanged: (value) => setLocal(() => classId = value ?? classId),
          ),
          actions: [
            TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('Cancel')),
            FilledButton(onPressed: () => Navigator.pop(context, true), child: const Text('Share')),
          ],
        ),
      ),
    );
    if (ok != true || !mounted) return;
    try {
      note = await context.read<Session>().api.shareNote(note.id, classId);
      setState(() {});
    } catch (err) {
      if (mounted) await showError(context, err);
    }
  }

  @override
  void dispose() {
    controller.dispose();
    title.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final user = context.watch<Session>().user!;
    final mine = user.id == note.authorId && user.role != 'PARENT';
    return Scaffold(
      appBar: AppBar(
        title: Text(mine ? 'Edit note' : 'Note'),
        actions: [
          if (mine && user.role == 'TEACHER')
            IconButton(onPressed: note.shared ? () async {
              note = await context.read<Session>().api.unshareNote(note.id);
              setState(() {});
            } : share, icon: Icon(note.shared ? Icons.link_off : Icons.share)),
          if (mine) IconButton(onPressed: saving ? null : save, icon: const Icon(Icons.save)),
        ],
      ),
      body: Column(
        children: [
          Padding(
            padding: const EdgeInsets.fromLTRB(16, 12, 16, 0),
            child: TextField(controller: title, readOnly: !mine, style: const TextStyle(fontSize: 22), decoration: const InputDecoration(border: InputBorder.none, hintText: 'Title')),
          ),
          if (mine && subjects.isNotEmpty)
            Padding(
              padding: const EdgeInsets.symmetric(horizontal: 16),
              child: DropdownButton<int?>(
                value: note.subjectId,
                hint: const Text('Subject'),
                isExpanded: true,
                items: [
                  const DropdownMenuItem(value: null, child: Text('Unfiled')),
                  for (final subject in subjects) DropdownMenuItem(value: subject.id, child: Text(subject.name)),
                ],
                onChanged: (value) => setState(() => note = Note(
                      id: note.id,
                      title: note.title,
                      content: note.content,
                      shared: note.shared,
                      authorId: note.authorId,
                      authorName: note.authorName,
                      subjectId: value,
                      subjectName: note.subjectName,
                      classId: note.classId,
                      className: note.className,
                    )),
              ),
            ),
          if (mine) QuillSimpleToolbar(controller: controller),
          Expanded(
            child: QuillEditor.basic(controller: controller),
          ),
        ],
      ),
    );
  }
}
