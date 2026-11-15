package lab1.service;

import java.util.List;

/** One page of a result set, independent of the web layer and of the storage. */
public record PageResult<T>(List<T> content, int page, int size, long totalElements) {
}
