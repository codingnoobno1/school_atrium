import 'package:flutter/material.dart';
import 'package:flutter_quill/flutter_quill.dart';
import 'package:provider/provider.dart';

import 'desk.dart';
import 'session.dart';
import 'theme.dart';

void main() {
  WidgetsFlutterBinding.ensureInitialized();
  runApp(const AtriumApp());
}

class AtriumApp extends StatefulWidget {
  const AtriumApp({super.key});

  @override
  State<AtriumApp> createState() => _AtriumAppState();
}

class _AtriumAppState extends State<AtriumApp> {
  final session = Session();

  @override
  void initState() {
    super.initState();
    session.restore();
  }

  @override
  Widget build(BuildContext context) {
    return ChangeNotifierProvider.value(
      value: session,
      child: MaterialApp(
        title: 'Atrium',
        debugShowCheckedModeBanner: false,
        localizationsDelegates: FlutterQuillLocalizations.localizationsDelegates,
        supportedLocales: FlutterQuillLocalizations.supportedLocales,
        theme: ThemeData(
          colorScheme: ColorScheme.fromSeed(seedColor: leaf, primary: leaf, surface: cream),
          scaffoldBackgroundColor: cream,
          fontFamily: 'Segoe UI',
          appBarTheme: const AppBarTheme(backgroundColor: deep, foregroundColor: Color(0xFFF4EFE4)),
          inputDecorationTheme: const InputDecorationTheme(border: OutlineInputBorder()),
        ),
        home: const Gate(),
      ),
    );
  }
}

class Gate extends StatelessWidget {
  const Gate({super.key});

  @override
  Widget build(BuildContext context) {
    final session = context.watch<Session>();
    if (!session.ready) {
      return const Scaffold(body: Center(child: CircularProgressIndicator()));
    }
    if (session.user == null) return const LoginPage();
    return Desk(key: ValueKey(session.user!.id));
  }
}

class LoginPage extends StatefulWidget {
  const LoginPage({super.key});

  @override
  State<LoginPage> createState() => _LoginPageState();
}

class _LoginPageState extends State<LoginPage> {
  final email = TextEditingController(text: 'aanya@atrium.school');
  final password = TextEditingController(text: 'atrium123');
  String? error;
  bool busy = false;

  Future<void> submit(String mail) async {
    setState(() {
      busy = true;
      error = null;
    });
    email.text = mail;
    try {
      await context.read<Session>().login(mail, password.text);
    } catch (err) {
      setState(() => error = err.toString());
    } finally {
      if (mounted) setState(() => busy = false);
    }
  }

  @override
  void dispose() {
    email.dispose();
    password.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: SafeArea(
        child: ListView(
          padding: const EdgeInsets.all(24),
          children: [
            const SizedBox(height: 24),
            const Text('Atrium', style: TextStyle(fontSize: 42, color: deep, fontWeight: FontWeight.w600)),
            const Text('The school day, kept in one place.'),
            const SizedBox(height: 24),
            TextField(controller: email, decoration: const InputDecoration(labelText: 'Email')),
            const SizedBox(height: 12),
            TextField(controller: password, obscureText: true, decoration: const InputDecoration(labelText: 'Password')),
            if (error != null) Padding(padding: const EdgeInsets.only(top: 12), child: Text(error!, style: const TextStyle(color: Color(0xFF9A3412)))),
            const SizedBox(height: 16),
            FilledButton(
              onPressed: busy ? null : () => submit(email.text.trim()),
              child: Text(busy ? 'Opening…' : 'Enter the school'),
            ),
            const SizedBox(height: 16),
            const Text('Sample desks'),
            Wrap(
              spacing: 8,
              children: [
                ActionChip(label: const Text('Meera Rao'), onPressed: busy ? null : () => submit('rao@atrium.school')),
                ActionChip(label: const Text('Aanya'), onPressed: busy ? null : () => submit('aanya@atrium.school')),
                ActionChip(label: const Text('Vikram'), onPressed: busy ? null : () => submit('vikram@atrium.school')),
              ],
            ),
            const SizedBox(height: 12),
            const Text('Password atrium123. Start the Spring server on port 8080 first.'),
          ],
        ),
      ),
    );
  }
}
