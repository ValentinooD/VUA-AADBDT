package me.valentinood.repository;

import me.valentinood.model.log.LogEntry;
import me.valentinood.model.User;
import me.valentinood.table.LogTable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LogRepository implements ILogRepository {
    private static final Logger LOGGER = LoggerFactory.getLogger(LogRepository.class);
    private final LogTable logTable;
    private final IUserRepository userRepository;

    public LogRepository(LogTable logTable, IUserRepository userRepository) {
        this.logTable = logTable;
        this.userRepository = userRepository;
    }

    @Override
    public List<LogEntry> getAll() {
        try {
            return logTable.getAll().stream().map(this::fillUser).toList();
        } catch (SQLException ex) {
            LOGGER.error("Failed to getAll()", ex);
            return new ArrayList<>();
        }
    }

    @Override
    public List<LogEntry> getAllFor(User user) {
        try {
            return logTable.getAllFor(user.getId()).stream().map(this::fillUser).toList();
        } catch (SQLException ex) {
            LOGGER.error("Failed to getAllFor()", ex);
            return new ArrayList<>();
        }
    }

    @Override
    public void save(LogEntry entry) {
        try {
            logTable.save(entry);
        } catch (SQLException ex) {
            LOGGER.error("Failed to save entry", ex);
        }
    }

    private LogEntry fillUser(LogEntry entry) {
        Optional<User> opt = userRepository.getUser(entry.getUserId());
        opt.ifPresent(entry::setUser);
        return entry;
    }
}
