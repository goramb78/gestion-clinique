module com.bibliotheque.gestion_clinique {
    requires javafx.controls;
    requires javafx.fxml;

    // Hibernate / JPA
    requires jakarta.persistence;
    requires org.hibernate.orm.core;

    // BCrypt
    requires jbcrypt;

    // iText PDF
    requires itextpdf;

    //  Ouvrir les packages
    opens com.bibliotheque.gestion_clinique
            to javafx.graphics, javafx.fxml;
    opens com.bibliotheque.gestion_clinique.modele
            to org.hibernate.orm.core, javafx.base;
    opens com.bibliotheque.gestion_clinique.modele.enums
            to org.hibernate.orm.core;
    opens com.bibliotheque.gestion_clinique.vue
            to javafx.fxml;

    //  Exporter les packages
    exports com.bibliotheque.gestion_clinique.vue;
    exports com.bibliotheque.gestion_clinique.modele;
    exports com.bibliotheque.gestion_clinique.modele.enums;
    exports com.bibliotheque.gestion_clinique.service;
    exports com.bibliotheque.gestion_clinique.repository;
    exports com.bibliotheque.gestion_clinique.util;
}

