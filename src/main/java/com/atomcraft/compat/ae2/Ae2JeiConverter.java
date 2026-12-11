package com.atomcraft.compat.ae2;

import appeng.api.stacks.GenericStack;
import appeng.client.api.integrations.jei.IngredientConverter;
import com.atomcraft.compat.jei.ElementIngredient;
import mezz.jei.api.ingredients.IIngredientType;
import org.jspecify.annotations.Nullable;

/**
 * Elementos do JEI ↔ elementos do AE2: com isso o "+" das receitas do JEI (Forja de Ligas, Sintetizador...) põe os
 * elementos, com a quantidade, no Terminal de Codificação de Padrões; também dá para arrastar um elemento do JEI
 * para os slots de um padrão de processamento.
 */
final class Ae2JeiConverter implements IngredientConverter<ElementIngredient.ElementStack> {

    static boolean register() {
        return appeng.client.api.integrations.jei.IngredientConverters.register(new Ae2JeiConverter());
    }

    @Override
    public IIngredientType<ElementIngredient.ElementStack> getIngredientType() {
        return ElementIngredient.TYPE;
    }

    @Override
    public ElementIngredient.@Nullable ElementStack getIngredientFromStack(GenericStack stack) {
        return stack.what() instanceof ElementKey key ? new ElementIngredient.ElementStack(key.element(), Math.max(1, stack.amount())) : null;
    }

    @Override
    public @Nullable GenericStack getStackFromIngredient(ElementIngredient.ElementStack ingredient) {
        return new GenericStack(ElementKey.of(ingredient.element()), Math.max(1, ingredient.amount()));
    }
}
