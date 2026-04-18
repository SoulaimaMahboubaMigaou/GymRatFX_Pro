package tn.gymrat.util;

import java.security.SecureRandom;
import java.time.Year;
import java.util.function.IntSupplier;

public final class CodeGenerator {
    private static final SecureRandom rnd = new SecureRandom();

    private CodeGenerator() {}

    public static String newClientCode() {
        IntSupplier sixDigits = () -> 100000 + rnd.nextInt(900000);
        return "CL-" + Year.now().getValue() + "-" + sixDigits.getAsInt();
    }
}

