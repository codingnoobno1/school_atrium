export type Role = "TEACHER" | "STUDENT" | "PARENT";

export type User = {
  id: number;
  name: string;
  email: string;
  role: Role;
  classId: number | null;
  className: string | null;
  linkedStudentId: number | null;
  linkedStudentName: string | null;
};

export type AuthResponse = { token: string; user: User };

export type SchoolClass = { id: number; name: string };

export type Subject = { id: number; name: string; code: string; color: string };

export type Note = {
  id: number;
  title: string;
  content: string;
  shared: boolean;
  subjectId: number | null;
  subjectName: string | null;
  subjectColor: string | null;
  classId: number | null;
  className: string | null;
  authorId: number;
  authorName: string;
  updatedAt: string;
};

export type Discussion = {
  id: number;
  title: string;
  classId: number | null;
  className: string | null;
  topic: string;
  updatedAt: string;
  messageCount: number;
};

export type ChatMessage = {
  id: number;
  body: string;
  authorId: number;
  authorName: string;
  authorRole: string;
  createdAt: string;
};

export type StudyBlock = {
  id: number;
  subjectId: number | null;
  subjectName: string;
  color: string;
  day: string;
  startTime: string;
  endTime: string;
  focus: string;
  done: boolean;
};

export type Period = {
  id: number;
  classId: number;
  className: string;
  teacherId: number;
  teacherName: string;
  subject: string;
  day: string;
  startTime: string;
  endTime: string;
  room: string;
  color: string;
};

export type Meeting = {
  id: number;
  teacherId: number;
  teacherName: string;
  studentId: number;
  studentName: string;
  parentId: number | null;
  parentName: string;
  startsAt: string;
  durationMin: number;
  room: string;
  agenda: string;
  notes: string;
  parentNote: string;
  status: "SCHEDULED" | "DONE" | "CANCELLED";
};

export type Dashboard = {
  focusDay: string;
  focusLabel: string;
  periods: Period[];
  meetings: Meeting[];
  notes: Note[];
  study: StudyBlock[];
  discussions: number;
};

export type RegisterBody = {
  name: string;
  email: string;
  password: string;
  role: Role;
  classId?: number | null;
  studentEmail?: string | null;
};
