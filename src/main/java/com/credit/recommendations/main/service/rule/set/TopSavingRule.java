package com.credit.recommendations.main.service.rule.set;

import com.credit.recommendations.main.model.TransactionsInformation;
import com.credit.recommendations.main.model.dto.controller.ProductDto;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

import static com.credit.recommendations.main.model.enums.ProductType.*;
import static com.credit.recommendations.main.model.enums.TransactionType.*;

@Component
public class TopSavingRule implements RecommendationRuleSet {
    /**
     * 1) Пользователь использует как минимум один продукт с типом DEBIT. <br>
     * 2) Сумма пополнений по всем продуктам типа DEBIT больше или равна 50 000 ₽ ИЛИ Сумма пополнений по всем продуктам типа SAVING больше или равна 50 000 ₽.<br>
     * 3) Сумма пополнений по всем продуктам типа DEBIT больше, чем сумма трат по всем продуктам типа DEBIT.<br>
     */
    @Override
    public Optional<ProductDto> checkRecommendationByTransactionsInformation(TransactionsInformation transactionsInformation) {
        if (transactionsInformation.isUsedProductType(DEBIT)
                && ((transactionsInformation.getSum(DEBIT, DEPOSIT) >= 50_000) || (transactionsInformation.getSum(SAVING, DEPOSIT) >= 50_000))
                && transactionsInformation.getSum(DEBIT, DEPOSIT) > transactionsInformation.getSum(DEBIT, WITHDRAW)
        ) {
            return Optional.of(new ProductDto("Top Saving"
                    , UUID.fromString("59efc529-2fff-41af-baff-90ccd7402925")
                    , """
                    Откройте свою собственную «Копилку» с нашим банком! \
                    «Копилка» — это уникальный банковский инструмент, который поможет вам легко и удобно накапливать деньги на важные цели. \
                    Больше никаких забытых чеков и потерянных квитанций — всё под контролем!
                    
                    Преимущества «Копилки»:
                    
                    Накопление средств на конкретные цели. Установите лимит и срок накопления, \
                    и банк будет автоматически переводить определенную сумму на ваш счет.
                    
                    Прозрачность и контроль. Отслеживайте свои доходы и расходы, контролируйте процесс накопления \
                    и корректируйте стратегию при необходимости.
                    
                    Безопасность и надежность. Ваши средства находятся под защитой банка, а доступ к ним\
                     возможен только через мобильное приложение или интернет-банкинг.
                    
                    Начните использовать «Копилку» уже сегодня и станьте ближе к своим финансовым целям!"""));
        } else {
            return Optional.empty();
        }
    }
}
