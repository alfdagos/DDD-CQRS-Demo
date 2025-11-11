package it.alf.ddd.application.cqrs;

/**
 * Generic QueryHandler contract for a query of type Q that returns R.
 */
public interface QueryHandler<Q, R> {
    R handle(Q query);
    Class<?> queryType();
}
