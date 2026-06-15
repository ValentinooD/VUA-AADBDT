package me.valentinood.logging;

import me.valentinood.model.User;
import me.valentinood.model.enums.EnumLogAction;
import me.valentinood.model.log.LogEntry;
import me.valentinood.repository.ILogRepository;
import me.valentinood.repository.RepositoryFactory;
import me.valentinood.util.StringUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ActionLogger {
    private static final Logger LOGGER = LoggerFactory.getLogger(ActionLogger.class);
    private final ILogRepository logRepository = RepositoryFactory.getLogRepository();

    private final Class<?> module;

    public ActionLogger(Class<?> module) {
        this.module = module;
    }

    public void log(EnumLogAction action, User user, String... params) {
        String text = action.getFormatString();
        int count = StringUtil.count(text, EnumLogAction.PARAM_PLACEHOLDER);

        for (int i = 0; i < count; i++) {
            String param = "[???]";

            // We have to make it as safe as possible
            if (params.length > i) {
                param = params[i];
            }

            text = text.replace(EnumLogAction.PARAM_PLACEHOLDER, param);
        }

        if (count < params.length) {
            StringBuilder sb = new StringBuilder(text);
            sb.append(" -- PARAMETER PLACEHOLDER MISSING! PARAMETERS: ");
            for (int i = count; i < params.length; i++) {
                sb.append(params[i]);
                sb.append(" | ");
            }
            text = sb.toString();
        }

        LogEntry entry = new LogEntry(module.getName(), user.getId(), action, text);
        logRepository.save(entry);

        LOGGER.info(entry.toString());
    }
}
