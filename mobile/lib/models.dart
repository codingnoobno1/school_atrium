int asInt(dynamic value) => (value as num).toInt();

int? asIntOrNull(dynamic value) => value == null ? null : (value as num).toInt();

class User {
  User({
    required this.id,
    required this.name,
    required this.email,
    required this.role,
    this.classId,
    this.className,
    this.linkedStudentId,
    this.linkedStudentName,
  });

  final int id;
  final String name;
  final String email;
  final String role;
  final int? classId;
  final String? className;
  final int? linkedStudentId;
  final String? linkedStudentName;

  factory User.fromJson(Map<String, dynamic> json) => User(
        id: asInt(json['id']),
        name: json['name'] as String,
        email: json['email'] as String,
        role: json['role'] as String,
        classId: asIntOrNull(json['classId']),
        className: json['className'] as String?,
        linkedStudentId: asIntOrNull(json['linkedStudentId']),
        linkedStudentName: json['linkedStudentName'] as String?,
      );

  Map<String, dynamic> toJson() => {
        'id': id,
        'name': name,
        'email': email,
        'role': role,
        'classId': classId,
        'className': className,
        'linkedStudentId': linkedStudentId,
        'linkedStudentName': linkedStudentName,
      };
}

class SchoolClass {
  SchoolClass({required this.id, required this.name});
  final int id;
  final String name;
  factory SchoolClass.fromJson(Map<String, dynamic> json) => SchoolClass(id: asInt(json['id']), name: json['name'] as String);
}

class Subject {
  Subject({required this.id, required this.name, required this.code, required this.color});
  final int id;
  final String name;
  final String code;
  final String color;
  factory Subject.fromJson(Map<String, dynamic> json) => Subject(
        id: asInt(json['id']),
        name: json['name'] as String,
        code: json['code'] as String? ?? '',
        color: json['color'] as String? ?? '#1f6b4a',
      );
}

class Note {
  Note({
    required this.id,
    required this.title,
    required this.content,
    required this.shared,
    required this.authorId,
    required this.authorName,
    this.subjectId,
    this.subjectName,
    this.subjectColor,
    this.classId,
    this.className,
  });
  final int id;
  final String title;
  final String content;
  final bool shared;
  final int authorId;
  final String authorName;
  final int? subjectId;
  final String? subjectName;
  final String? subjectColor;
  final int? classId;
  final String? className;

  factory Note.fromJson(Map<String, dynamic> json) => Note(
        id: asInt(json['id']),
        title: json['title'] as String,
        content: json['content'] as String? ?? '[]',
        shared: json['shared'] == true,
        authorId: asInt(json['authorId']),
        authorName: json['authorName'] as String? ?? '',
        subjectId: asIntOrNull(json['subjectId']),
        subjectName: json['subjectName'] as String?,
        subjectColor: json['subjectColor'] as String?,
        classId: asIntOrNull(json['classId']),
        className: json['className'] as String?,
      );
}

class Discussion {
  Discussion({required this.id, required this.title, required this.messageCount, this.className, this.topic});
  final int id;
  final String title;
  final int messageCount;
  final String? className;
  final String? topic;
  factory Discussion.fromJson(Map<String, dynamic> json) => Discussion(
        id: asInt(json['id']),
        title: json['title'] as String,
        messageCount: asInt(json['messageCount']),
        className: json['className'] as String?,
        topic: json['topic'] as String?,
      );
}

class ChatMessage {
  ChatMessage({required this.id, required this.body, required this.authorId, required this.authorName, required this.authorRole});
  final int id;
  final String body;
  final int authorId;
  final String authorName;
  final String authorRole;
  factory ChatMessage.fromJson(Map<String, dynamic> json) => ChatMessage(
        id: asInt(json['id']),
        body: json['body'] as String,
        authorId: asInt(json['authorId']),
        authorName: json['authorName'] as String,
        authorRole: json['authorRole'] as String,
      );
}

class StudyBlock {
  StudyBlock({
    required this.id,
    required this.subjectName,
    required this.color,
    required this.day,
    required this.startTime,
    required this.endTime,
    required this.focus,
    required this.done,
    this.subjectId,
  });
  final int id;
  final String subjectName;
  final String color;
  final String day;
  final String startTime;
  final String endTime;
  final String focus;
  final bool done;
  final int? subjectId;

  factory StudyBlock.fromJson(Map<String, dynamic> json) => StudyBlock(
        id: asInt(json['id']),
        subjectName: json['subjectName'] as String,
        color: json['color'] as String? ?? '#1f6b4a',
        day: json['day'] as String,
        startTime: json['startTime'] as String,
        endTime: json['endTime'] as String,
        focus: json['focus'] as String? ?? '',
        done: json['done'] == true,
        subjectId: asIntOrNull(json['subjectId']),
      );

  Map<String, dynamic> toJson({bool? done}) => {
        'subjectId': subjectId,
        'subjectName': subjectName,
        'color': color,
        'day': day,
        'startTime': startTime,
        'endTime': endTime,
        'focus': focus,
        'done': done ?? this.done,
      };
}

class Period {
  Period({
    required this.id,
    required this.classId,
    required this.className,
    required this.teacherId,
    required this.teacherName,
    required this.subject,
    required this.day,
    required this.startTime,
    required this.endTime,
    required this.room,
    required this.color,
  });
  final int id;
  final int classId;
  final String className;
  final int teacherId;
  final String teacherName;
  final String subject;
  final String day;
  final String startTime;
  final String endTime;
  final String room;
  final String color;

  factory Period.fromJson(Map<String, dynamic> json) => Period(
        id: asInt(json['id']),
        classId: asInt(json['classId']),
        className: json['className'] as String,
        teacherId: asInt(json['teacherId']),
        teacherName: json['teacherName'] as String,
        subject: json['subject'] as String,
        day: json['day'] as String,
        startTime: json['startTime'] as String,
        endTime: json['endTime'] as String,
        room: json['room'] as String? ?? '',
        color: json['color'] as String? ?? '#1f6b4a',
      );
}

class Meeting {
  Meeting({
    required this.id,
    required this.teacherId,
    required this.teacherName,
    required this.studentId,
    required this.studentName,
    required this.parentName,
    required this.startsAt,
    required this.durationMin,
    required this.room,
    required this.agenda,
    required this.notes,
    required this.parentNote,
    required this.status,
    this.parentId,
  });
  final int id;
  final int teacherId;
  final String teacherName;
  final int studentId;
  final String studentName;
  final int? parentId;
  final String parentName;
  final String startsAt;
  final int durationMin;
  final String room;
  final String agenda;
  final String notes;
  final String parentNote;
  final String status;

  factory Meeting.fromJson(Map<String, dynamic> json) => Meeting(
        id: asInt(json['id']),
        teacherId: asInt(json['teacherId']),
        teacherName: json['teacherName'] as String,
        studentId: asInt(json['studentId']),
        studentName: json['studentName'] as String,
        parentId: asIntOrNull(json['parentId']),
        parentName: json['parentName'] as String? ?? '',
        startsAt: json['startsAt'] as String,
        durationMin: asInt(json['durationMin']),
        room: json['room'] as String? ?? '',
        agenda: json['agenda'] as String? ?? '',
        notes: json['notes'] as String? ?? '',
        parentNote: json['parentNote'] as String? ?? '',
        status: json['status'] as String,
      );
}

class Dashboard {
  Dashboard({
    required this.focusDay,
    required this.focusLabel,
    required this.periods,
    required this.meetings,
    required this.notes,
    required this.study,
    required this.discussions,
  });
  final String focusDay;
  final String focusLabel;
  final List<Period> periods;
  final List<Meeting> meetings;
  final List<Note> notes;
  final List<StudyBlock> study;
  final int discussions;

  factory Dashboard.fromJson(Map<String, dynamic> json) => Dashboard(
        focusDay: json['focusDay'] as String,
        focusLabel: json['focusLabel'] as String,
        periods: parseList(json['periods'], Period.fromJson),
        meetings: parseList(json['meetings'], Meeting.fromJson),
        notes: parseList(json['notes'], Note.fromJson),
        study: parseList(json['study'], StudyBlock.fromJson),
        discussions: asInt(json['discussions']),
      );
}

List<T> parseList<T>(dynamic data, T Function(Map<String, dynamic>) parse) {
  return (data as List).map((item) => parse(Map<String, dynamic>.from(item as Map))).toList();
}

String dayLabel(String day) {
  final lower = day.toLowerCase();
  return '${lower[0].toUpperCase()}${lower.substring(1)}';
}
