package com.credit.recommendations.main.service.rule.set;

import com.credit.recommendations.main.model.TransactionsInformation;
import com.credit.recommendations.main.model.dto.controller.ProductDto;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

import static com.credit.recommendations.main.model.enums.ProductType.*;
import static com.credit.recommendations.main.model.enums.TransactionType.*;

@Component
public class InvestFiveHundredRule implements RecommendationRuleSet {
    /**
     * 1) Пользователь использует как минимум один продукт с типом DEBIT.<br>
     * 2) Пользователь не использует продукты с типом INVEST.<br>
     * 3) Сумма пополнений продуктов с типом SAVING больше 1000 ₽<br>
     */
    @Override
    public Optional<ProductDto> checkRecommendationByTransactionsInformation(TransactionsInformation transactionsInformation) {
        if (transactionsInformation.isUsedProductType(DEBIT)
                && !transactionsInformation.isUsedProductType(INVEST)
                && transactionsInformation.getSum(SAVING, DEPOSIT) > 1000) {
            return Optional.of(new ProductDto(
                    "Invest 500"
                    , UUID.fromString("147f6a0f-3b91-413b-ab99-87f081d60d5a")
                    , """
                    Откройте свой путь к успеху с индивидуальным инвестиционным счетом (ИИС) от нашего банка!\
                     Воспользуйтесь налоговыми льготами и начните инвестировать с умом.\
                     Пополните счет до конца года и получите выгоду в виде вычета на взнос в следующем налоговом периоде.\
                     Не упустите возможность разнообразить свой портфель, снизить риски и следить за актуальными рыночными тенденциями.\
                     Откройте ИИС сегодня и станьте ближе к финансовой независимости!"""));
        } else {
            return Optional.empty();
        }
    }
}
