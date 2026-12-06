import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import 'screens/discuss.dart';
import 'screens/home.dart';
import 'screens/meetings.dart';
import 'screens/notes.dart';
import 'screens/planner.dart';
import 'screens/study.dart';
import 'screens/subjects.dart';
import 'screens/timetable.dart';
import 'session.dart';
import 'theme.dart';

class Dest {
  const Dest(this.label, this.icon, this.page);
  final String label;
  final IconData icon;
  final Widget page;
}

class Desk extends StatefulWidget {
  const Desk({super.key});

  @override
  State<Desk> createState() => _DeskState();
}

class _DeskState extends State<Desk> {
  int index = 0;

  @override
  Widget build(BuildContext context) {
    final user = context.watch<Session>().user!;
    final pages = <Dest>[
      const Dest('Home', Icons.home_outlined, HomeScreen()),
      const Dest('Subjects', Icons.menu_book_outlined, SubjectsScreen()),
      const Dest('Notes', Icons.edit_note, NotesScreen()),
      if (user.role != 'PARENT') const Dest('Discussion', Icons.forum_outlined, DiscussScreen()),
      if (user.role == 'STUDENT') const Dest('Study', Icons.grid_on, StudyScreen()),
      const Dest('Timetable', Icons.calendar_view_week, TimetableScreen()),
      if (user.role == 'TEACHER') const Dest('Planner', Icons.schedule, PlannerScreen()),
      const Dest('Meetings', Icons.groups_outlined, MeetingsScreen()),
    ];
    final current = index.clamp(0, pages.length - 1);
    final wide = MediaQuery.sizeOf(context).width > 800;

    return Scaffold(
      appBar: AppBar(
        title: Text(pages[current].label),
        actions: [
          Padding(
            padding: const EdgeInsets.only(right: 8),
            child: Center(child: Text(user.name, style: const TextStyle(fontSize: 13))),
          ),
          IconButton(
            tooltip: 'Sign out',
            onPressed: () => context.read<Session>().logout(),
            icon: const Icon(Icons.logout),
          ),
        ],
      ),
      drawer: wide
          ? null
          : Drawer(
              child: ListView(
                children: [
                  const DrawerHeader(child: Text('Atrium', style: TextStyle(fontSize: 32, color: deep))),
                  for (var i = 0; i < pages.length; i++)
                    ListTile(
                      leading: Icon(pages[i].icon),
                      title: Text(pages[i].label),
                      selected: i == current,
                      onTap: () {
                        setState(() => index = i);
                        Navigator.pop(context);
                      },
                    ),
                ],
              ),
            ),
      body: Row(
        children: [
          if (wide)
            NavigationRail(
              backgroundColor: deep,
              selectedIndex: current,
              onDestinationSelected: (value) => setState(() => index = value),
              labelType: NavigationRailLabelType.all,
              selectedIconTheme: const IconThemeData(color: Color(0xFFE7F6EE)),
              unselectedIconTheme: const IconThemeData(color: Color(0xFFB7CBBF)),
              selectedLabelTextStyle: const TextStyle(color: Color(0xFFE7F6EE), fontSize: 12),
              unselectedLabelTextStyle: const TextStyle(color: Color(0xFFB7CBBF), fontSize: 12),
              destinations: [
                for (final page in pages) NavigationRailDestination(icon: Icon(page.icon), label: Text(page.label)),
              ],
            ),
          Expanded(child: pages[current].page),
        ],
      ),
    );
  }
}
