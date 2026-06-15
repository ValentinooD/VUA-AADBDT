package me.valentinood.repository;

import me.valentinood.model.log.LogEntry;
import me.valentinood.model.User;

import java.util.List;

public interface ILogRepository {
    List<LogEntry> getAll();
    List<LogEntry> getAllFor(User user);

    void save(LogEntry entry);
}
