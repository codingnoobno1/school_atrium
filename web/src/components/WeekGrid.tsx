"use client";

import { dayLabel } from "@/lib/format";
import type { Period } from "@/lib/types";

const START = 8 * 60;
const END = 16 * 60;
const DAYS = ["MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY"];

function minutes(value: string) {
  const [hour, minute] = value.split(":").map(Number);
  return hour * 60 + minute;
}

export function WeekGrid({ periods, onSelect, mineId }: { periods: Period[]; onSelect?: (period: Period) => void; mineId?: number }) {
  const span = END - START;
  return (
    <div className="week-scroll">
      <div className="week">
        <div className="week-head">
          <div />
          {DAYS.map((day) => <div key={day}>{dayLabel(day).slice(0, 3)}</div>)}
        </div>
        <div className="week-body">
          <div className="hours">
            {Array.from({ length: 8 }, (_, index) => (
              <span key={index} style={{ top: `${(index / 8) * 100}%` }}>{String(8 + index).padStart(2, "0")}:00</span>
            ))}
          </div>
          {DAYS.map((day) => (
            <div key={day} className="day-col">
              {periods.filter((period) => period.day === day).map((period) => {
                const top = ((minutes(period.startTime) - START) / span) * 100;
                const height = Math.max(8, ((minutes(period.endTime) - minutes(period.startTime)) / span) * 100);
                return (
                  <button
                    type="button"
                    key={period.id}
                    className={period.teacherId === mineId ? "block mine" : "block"}
                    style={{ top: `${top}%`, height: `${height}%`, background: period.color }}
                    onClick={() => onSelect?.(period)}
                  >
                    <strong>{period.subject}</strong>
                    <span>{period.startTime}–{period.endTime}</span>
                    <span>{period.className} · {period.room}</span>
                  </button>
                );
              })}
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
