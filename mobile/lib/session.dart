import 'dart:convert';

import 'package:flutter/material.dart';
import 'package:shared_preferences/shared_preferences.dart';

import 'api.dart';
import 'models.dart';

class Session extends ChangeNotifier {
  String? token;
  User? user;
  bool ready = false;

  Api get api => Api(token);

  Future<void> restore() async {
    final prefs = await SharedPreferences.getInstance();
    token = prefs.getString('atrium.token');
    final raw = prefs.getString('atrium.user');
    if (token != null && raw != null) {
      user = User.fromJson(Map<String, dynamic>.from(jsonDecode(raw) as Map));
    }
    ready = true;
    notifyListeners();
  }

  Future<void> login(String email, String password) async {
    final result = await signIn(email, password);
    token = result.token;
    user = result.user;
    final prefs = await SharedPreferences.getInstance();
    await prefs.setString('atrium.token', token!);
    await prefs.setString('atrium.user', jsonEncode(user!.toJson()));
    notifyListeners();
  }

  Future<void> logout() async {
    token = null;
    user = null;
    final prefs = await SharedPreferences.getInstance();
    await prefs.remove('atrium.token');
    await prefs.remove('atrium.user');
    notifyListeners();
  }
}
