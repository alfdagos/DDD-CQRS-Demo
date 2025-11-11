package it.alf.ddd.application.cqrs;

/**
 * Generic CommandHandler contract for a command of type C that returns R.
 */
public interface CommandHandler<C, R> {
    R handle(C command);
    Class<?> commandType();
}
