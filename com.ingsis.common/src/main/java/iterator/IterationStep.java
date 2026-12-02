/*
 * My Project
 */

package iterator;

public record IterationStep<T>(T value, SafeIterator<?> next) {
    public <S extends SafeIterator<?>> S nextStream() {
        return (S) next;
    }
}
