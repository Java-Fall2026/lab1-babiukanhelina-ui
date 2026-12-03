package ua.restaurant.io;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.restaurant.repository.EntityRepository;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

public class DataLoader<T> {
    private static final Logger LOGGER = LoggerFactory.getLogger(DataLoader.class);
    private final FileStorage<T> storage;
    private final Validator validator;
    private final EntityRepository<T> repository;
    private final Function<T, String> identity;

    public DataLoader(Class<T> type, Validator validator, EntityRepository<T> repository,
                      Function<T, String> identity) {
        this.storage = new FileStorage<>(type);
        this.validator = validator;
        this.repository = repository;
        this.identity = identity;
    }

    public LoadResult load(Path path) {
        List<RejectedRecord> rejected = new ArrayList<>();
        List<T> records;
        try {
            records = storage.load(path);
        } catch (IOException | RuntimeException exception) {
            LOGGER.error("Unable to read data file {}", path, exception);
            rejected.add(new RejectedRecord(0, "file", "Не вдалося прочитати файл: " + exception.getMessage()));
            LOGGER.error("File {}: read=0, added=0, rejected=1", path);
            return new LoadResult(0, 0, rejected);
        }
        int added = 0;
        for (int i = 0; i < records.size(); i++) {
            T item = records.get(i);
            Set<ConstraintViolation<T>> violations = validator.validate(item);
            if (!violations.isEmpty()) {
                for (ConstraintViolation<T> violation : violations) {
                    rejected.add(new RejectedRecord(i + 1, violation.getPropertyPath().toString(),
                            violation.getMessage()));
                }
                continue;
            }
            if (!repository.add(item)) {
                rejected.add(new RejectedRecord(i + 1, "identity",
                        "Дублікат ідентифікатора: " + identity.apply(item)));
                continue;
            }
            added++;
        }
        LOGGER.info("File {}: read={}, added={}, rejected={}",
                path, records.size(), added, rejected.size());
        rejected.forEach(item -> LOGGER.warn("Rejected record {}: {} - {}",
                item.recordNumber(), item.field(), item.message()));
        return new LoadResult(records.size(), added, rejected);
    }
}
