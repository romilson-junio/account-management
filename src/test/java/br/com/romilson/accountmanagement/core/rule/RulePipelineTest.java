package br.com.romilson.accountmanagement.core.rule;

import br.com.romilson.accountmanagement.core.exception.InvalidAmountException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Rule pipeline")
class RulePipelineTest {

    @Test
    @DisplayName("runs the rules in order")
    void shouldRunRulesInOrder() {
        List<String> executed = new ArrayList<>();
        RulePipeline<String> pipeline = new RulePipeline<>("test", List.of(
                subject -> executed.add("first"),
                subject -> executed.add("second")));

        pipeline.run("value");

        assertThat(executed).containsExactly("first", "second");
    }

    @Test
    @DisplayName("stops at the first violation")
    void shouldStopAtTheFirstViolation() {
        List<String> executed = new ArrayList<>();
        RulePipeline<String> pipeline = new RulePipeline<>("test", List.of(
                subject -> executed.add("first"),
                subject -> {
                    throw new InvalidAmountException("rejected");
                },
                subject -> executed.add("third")));

        assertThatThrownBy(() -> pipeline.run("value"))
                .isInstanceOf(InvalidAmountException.class)
                .hasMessage("rejected");

        assertThat(executed).containsExactly("first");
    }
}
