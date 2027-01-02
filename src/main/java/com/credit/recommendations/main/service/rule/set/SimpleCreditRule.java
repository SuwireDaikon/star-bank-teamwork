package com.credit.recommendations.main.service.rule.set;

import com.credit.recommendations.main.model.dto.controller.ProductDto;
import com.credit.recommendations.main.model.TransactionsInformation;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

import static com.credit.recommendations.main.model.enums.ProductType.*;
import static com.credit.recommendations.main.model.enums.TransactionType.*;

@Component
public class SimpleCreditRule implements RecommendationRuleSet {
    /**
     * 1) Пользователь не использует продукты с типом CREDIT.<br>
     * 2) Сумма пополнений по всем продуктам типа DEBIT больше, чем сумма трат по всем продуктам типа DEBIT.<br>
     * 3) Сумма трат по всем продуктам типа DEBIT больше, чем 100 000 ₽.<br>
     */
    @Override
    public Optional<ProductDto> checkRecommendationByTransactionsInformation(TransactionsInformation transactionsInformation) {
        if (!transactionsInformation.isUsedProductType(CREDIT)
                && transactionsInformation.getSum(DEBIT, DEPOSIT) > transactionsInformation.getSum(DEBIT, WITHDRAW)
                && transactionsInformation.getSum(DEBIT, WITHDRAW) > 100_000) {
            return Optional.of(new ProductDto("Простой кредит"
                    , UUID.fromString("ab138afb-f3ba-4a93-b74f-0fcee86d447f")
                    , """
                    Откройте мир выгодных кредитов с нами!
                    
                    Ищете способ быстро и без лишних хлопот получить нужную сумму? Тогда наш выгодный кредит — именно то, что вам нужно!\
                     Мы предлагаем низкие процентные ставки, гибкие условия и индивидуальный подход к каждому клиенту.
                    
                    Почему выбирают нас:
                    
                    Быстрое рассмотрение заявки. Мы ценим ваше время, поэтому процесс рассмотрения заявки занимает всего несколько часов.
                    
                    Удобное оформление. Подать заявку на кредит можно онлайн на нашем сайте или в мобильном приложении.
                    
                    Широкий выбор кредитных продуктов. Мы предлагаем кредиты на различные цели:\
                     покупку недвижимости, автомобиля, образование, лечение и многое другое.
                    
                    Не упустите возможность воспользоваться выгодными условиями кредитования от нашей компании!"""));
        } else {
            return Optional.empty();
        }
    }
}
