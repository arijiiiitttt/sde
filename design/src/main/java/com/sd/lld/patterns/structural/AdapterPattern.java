package com.sd.lld.patterns.structural;

import com.sd.common.T;

/** Adapter: make an incompatible interface (legacy / third-party) fit the one your code expects. */
public class AdapterPattern {
    interface PaymentGateway { String pay(double dollars); }                 // what our app expects
    static class LegacyBank { String makePaymentInCents(long cents) { return "legacy:" + cents; } } // what we have
    static class BankAdapter implements PaymentGateway {
        private final LegacyBank bank; BankAdapter(LegacyBank b) { bank = b; }
        public String pay(double dollars) { return bank.makePaymentInCents(Math.round(dollars * 100)); }
    }
    public static void main(String[] args) { T.eq("legacy:1250", new BankAdapter(new LegacyBank()).pay(12.5), "adapter"); }
}
