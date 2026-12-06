import 'dart:convert';

import 'package:http/http.dart' as http;

import 'config.dart';
import 'models.dart';

class ApiException implements Exception {
  ApiException(this.message);
  final String message;
  @override
  String toString() => message;
}

class Api {
  Api(this.token);
  final String? token;

  Future<dynamic> send(String method, String path, [Object? body]) async {
    final headers = {
      'Content-Type': 'application/json',
      if (token != null) 'Authorization': 'Bearer $token',
    };
    final uri = Uri.parse('$apiBase$path');
    late http.Response response;
    try {
      switch (method) {
        case 'POST':
          response = await http.post(uri, headers: headers, body: body == null ? null : jsonEncode(body));
        case 'PUT':
          response = await http.put(uri, headers: headers, body: jsonEncode(body));
        case 'PATCH':
          response = await http.patch(uri, headers: headers, body: jsonEncode(body));
        case 'DELETE':
          response = await http.delete(uri, headers: headers);
        default:
          response = await http.get(uri, headers: headers);
      }
    } catch (_) {
      throw ApiException('The school server is not running. Start it on port 8080.');
    }
    if (response.statusCode == 204 || response.body.isEmpty) return null;
    dynamic data;
    try {
      data = jsonDecode(response.body);
    } catch (_) {
      data = {'error': response.body};
    }
    if (response.statusCode >= 400) {
      final message = data is Map && data['error'] is String ? data['error'] as String : 'Request failed';
      throw ApiException(message);
    }
    return data;
  }

  Future<Dashboard> dashboard() async => Dashboard.fromJson(Map<String, dynamic>.from(await send('GET', '/api/dashboard') as Map));

  Future<List<Subject>> subjects() async => parseList(await send('GET', '/api/subjects'), Subject.fromJson);
  Future<Subject> saveSubject({int? id, required String name, required String code, required String color}) async {
    final body = {'name': name, 'code': code, 'color': color};
    final data = id == null
        ? await send('POST', '/api/subjects', body)
        : await send('PUT', '/api/subjects/$id', body);
    return Subject.fromJson(Map<String, dynamic>.from(data as Map));
  }

  Future<void> deleteSubject(int id) => send('DELETE', '/api/subjects/$id');

  Future<List<Note>> notes() async => parseList(await send('GET', '/api/notes'), Note.fromJson);
  Future<Note> saveNote({int? id, required String title, required String content, int? subjectId}) async {
    final body = {'title': title, 'content': content, 'subjectId': subjectId};
    final data = id == null ? await send('POST', '/api/notes', body) : await send('PUT', '/api/notes/$id', body);
    return Note.fromJson(Map<String, dynamic>.from(data as Map));
  }

  Future<Note> shareNote(int id, int classId) async =>
      Note.fromJson(Map<String, dynamic>.from(await send('POST', '/api/notes/$id/share', {'classId': classId}) as Map));
  Future<Note> unshareNote(int id) async => Note.fromJson(Map<String, dynamic>.from(await send('POST', '/api/notes/$id/unshare') as Map));
  Future<void> deleteNote(int id) => send('DELETE', '/api/notes/$id');

  Future<List<SchoolClass>> classes() async => parseList(await send('GET', '/api/classes'), SchoolClass.fromJson);
  Future<List<Discussion>> discussions() async => parseList(await send('GET', '/api/discussions'), Discussion.fromJson);
  Future<List<ChatMessage>> messages(int id) async => parseList(await send('GET', '/api/discussions/$id/messages'), ChatMessage.fromJson);
  Future<ChatMessage> postMessage(int id, String body) async =>
      ChatMessage.fromJson(Map<String, dynamic>.from(await send('POST', '/api/discussions/$id/messages', {'body': body}) as Map));
  Future<Discussion> createDiscussion({required String title, required String topic, int? classId}) async => Discussion.fromJson(
        Map<String, dynamic>.from(await send('POST', '/api/discussions', {'title': title, 'topic': topic, 'classId': classId}) as Map),
      );

  Future<List<StudyBlock>> study() async => parseList(await send('GET', '/api/study'), StudyBlock.fromJson);
  Future<StudyBlock> saveStudy(Map<String, dynamic> body, {int? id}) async {
    final data = id == null ? await send('POST', '/api/study', body) : await send('PUT', '/api/study/$id', body);
    return StudyBlock.fromJson(Map<String, dynamic>.from(data as Map));
  }

  Future<void> deleteStudy(int id) => send('DELETE', '/api/study/$id');
  Future<List<Period>> periods() async => parseList(await send('GET', '/api/periods'), Period.fromJson);
  Future<Period> savePeriod(Map<String, dynamic> body, {int? id}) async {
    final data = id == null ? await send('POST', '/api/periods', body) : await send('PUT', '/api/periods/$id', body);
    return Period.fromJson(Map<String, dynamic>.from(data as Map));
  }

  Future<void> deletePeriod(int id) => send('DELETE', '/api/periods/$id');
  Future<List<Meeting>> meetings() async => parseList(await send('GET', '/api/meetings'), Meeting.fromJson);
  Future<Meeting> bookMeeting(Map<String, dynamic> body) async =>
      Meeting.fromJson(Map<String, dynamic>.from(await send('POST', '/api/meetings', body) as Map));
  Future<Meeting> patchMeeting(int id, Map<String, dynamic> body) async =>
      Meeting.fromJson(Map<String, dynamic>.from(await send('PATCH', '/api/meetings/$id', body) as Map));
  Future<List<User>> directory() async => parseList(await send('GET', '/api/directory'), User.fromJson);
}

Future<({String token, User user})> signIn(String email, String password) async {
  final api = Api(null);
  final data = await api.send('POST', '/api/auth/login', {'email': email, 'password': password});
  return (token: data['token'] as String, user: User.fromJson(Map<String, dynamic>.from(data['user'] as Map)));
}
