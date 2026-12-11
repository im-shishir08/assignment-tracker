
package com.lifesync.service;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import com.lifesync.model.FocusSession;
import com.lifesync.model.Task;
import com.lifesync.repository.FocusSessionRepository;
import com.lifesync.repository.TaskRepository;

public class FocusService {

    private final FocusSessionRepository sessionRepository;
    private final TaskRepository taskRepository;

    public FocusService() {
        sessionRepository = new FocusSessionRepository();
        taskRepository = new TaskRepository();
    }

    public List<Task> getTasks() throws SQLException {
        return taskRepository.findAll();
    }

    public int startSession(Integer taskId) throws SQLException {

        return sessionRepository.startSession(
                taskId,
                LocalDateTime.now().toString()
        );
    }

    public boolean finishSession(
            int sessionId,
            int durationMinutes,
            boolean completed) throws SQLException {

        return sessionRepository.finishSession(
                sessionId,
                LocalDateTime.now().toString(),
                durationMinutes,
                completed
        );
    }

    public List<FocusSession> getRecentSessions()
            throws SQLException {

        return sessionRepository.findRecentSessions(20);
    }
}
