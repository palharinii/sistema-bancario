package sistema_bancario.model;

import java.math.BigDecimal;

final class ValidacaoMonetaria {
    private ValidacaoMonetaria() { }

    static void validarDuasCasasDecimais(BigDecimal valor, String campo) {
        if (valor.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException(campo + " não pode ter mais de duas casas decimais.");
        }
    }
}
