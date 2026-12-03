package br.com.romilson.accountmanagement.config;

import br.com.romilson.accountmanagement.core.model.command.account.CreateAccountCommand;
import br.com.romilson.accountmanagement.core.model.command.transfer.TransferCommand;
import br.com.romilson.accountmanagement.core.model.context.TransferContext;
import br.com.romilson.accountmanagement.core.rule.Rule;
import br.com.romilson.accountmanagement.core.rule.RulePipeline;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class RuleConfig {

    @Bean
    public RulePipeline<TransferCommand> transferBeforeLockRules(List<Rule<TransferCommand>> rules) {
        return new RulePipeline<>("transfer-before-lock", rules);
    }

    @Bean
    public RulePipeline<TransferContext> transferAfterLockRules(List<Rule<TransferContext>> rules) {
        return new RulePipeline<>("transfer-after-lock", rules);
    }

    @Bean
    public RulePipeline<CreateAccountCommand> createAccountRules(List<Rule<CreateAccountCommand>> rules) {
        return new RulePipeline<>("create-account", rules);
    }
}
