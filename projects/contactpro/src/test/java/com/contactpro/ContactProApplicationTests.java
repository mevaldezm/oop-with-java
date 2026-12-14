package com.contactpro;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ContactProApplicationTests {

    @Test
    void parseArgsRecognizesSupportedFlags() {
        assertEquals(new ContactProApplication.Options(false, false, false),
                ContactProApplication.parseArgs(new String[0]));
        assertEquals(new ContactProApplication.Options(true, false, false),
                ContactProApplication.parseArgs(new String[] { "--gui" }));
        assertEquals(new ContactProApplication.Options(true, true, false),
                ContactProApplication.parseArgs(new String[] { "--gui", "--memory" }));
        assertEquals(new ContactProApplication.Options(false, false, true),
                ContactProApplication.parseArgs(new String[] { "--help" }));
        assertEquals(new ContactProApplication.Options(false, false, true),
                ContactProApplication.parseArgs(new String[] { "-h" }));
    }

    @Test
    void parseArgsRejectsUnknownFlags() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> ContactProApplication.parseArgs(new String[] { "--gu" }));

        assertTrue(e.getMessage().contains("--gu"), e.getMessage());
    }
}
