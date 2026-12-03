package br.com.romilson.accountmanagement.core.rule;

import br.com.romilson.accountmanagement.core.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class RulePipeline<T> {

    private final String name;
    private final List<Rule<T>> rules;

    public RulePipeline(String name, List<Rule<T>> rules) {
        this.name = name;
        this.rules = List.copyOf(rules);
    }

    public void run(T subject) {
        for (Rule<T> rule : rules) {
            try {
                rule.check(subject);
            } catch (BusinessException ex) {
                log.warn("Rule pipeline '{}' rejected by {}: {}", name, nameOf(rule), ex.getMessage());
                throw ex;
            }
        }
    }

    private static String nameOf(Rule<?> rule) {
        return rule.getClass().getSimpleName();
    }
}
