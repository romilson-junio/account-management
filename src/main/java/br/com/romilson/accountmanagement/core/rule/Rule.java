package br.com.romilson.accountmanagement.core.rule;

public interface Rule<T> {

    void check(T subject);
}
