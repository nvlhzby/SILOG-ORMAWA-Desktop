package com.mycompany.silog.ormawa;

import com.mycompany.silog.ormawa.util.UITheme;
import com.mycompany.silog.ormawa.view.FormLogin;
import javax.swing.SwingUtilities;

/**
 * Titik masuk utama aplikasi desktop SILOG-ORMAWA.
 * Sistem Informasi Manajemen Inventaris dan Peminjaman Logistik Kepanitiaan HIMA TI.
 *
 * @author Hazby
 */
public class SILOGORMAWA {

    public static void main(String[] args) {
        UITheme.setupLookAndFeel();
        SwingUtilities.invokeLater(() -> {
            FormLogin login = new FormLogin();
            login.setVisible(true);
        });
    }
}
