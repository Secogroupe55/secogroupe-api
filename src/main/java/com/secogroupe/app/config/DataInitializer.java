package com.secogroupe.app.config;

import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.secogroupe.app.entity.CompanySettings;
import com.secogroupe.app.entity.Department;
import com.secogroupe.app.entity.Permission;
import com.secogroupe.app.entity.Position;
import com.secogroupe.app.entity.Role;
import com.secogroupe.app.repository.CompanySettingsRepository;
import com.secogroupe.app.repository.DepartmentRepository;
import com.secogroupe.app.repository.PermissionRepository;
import com.secogroupe.app.repository.PositionRepository;
import com.secogroupe.app.repository.RoleRepository;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final RoleRepository roleRepo;
    private final PermissionRepository permRepo;
    private final CompanySettingsRepository companySettingsRepo;
    private final DepartmentRepository departmentRepo;
    private final PositionRepository positionRepo;

    @Bean
    CommandLineRunner initData() {
        return args -> {
            // Employee permissions
            Permission createEmp  = upsert("CREATE_EMPLOYEE",  "Créer un employé",         "EMPLOYEES",   "CREATE");
            Permission readEmp    = upsert("READ_EMPLOYEE",    "Voir les employés",         "EMPLOYEES",   "READ");
            Permission updateEmp  = upsert("UPDATE_EMPLOYEE",  "Modifier un employé",       "EMPLOYEES",   "UPDATE");
            Permission deleteEmp  = upsert("DELETE_EMPLOYEE",  "Supprimer un employé",      "EMPLOYEES",   "DELETE");

            // User permissions
            Permission createUser  = upsert("CREATE_USER",    "Créer un utilisateur",       "USERS",       "CREATE");
            Permission readUser    = upsert("READ_USER",      "Voir les utilisateurs",      "USERS",       "READ");
            Permission updateUser  = upsert("UPDATE_USER",    "Modifier un utilisateur",    "USERS",       "UPDATE");
            Permission deleteUser  = upsert("DELETE_USER",    "Supprimer un utilisateur",   "USERS",       "DELETE");

            // Role permissions
            Permission createRole  = upsert("CREATE_ROLE",   "Créer un rôle",              "ROLES",       "CREATE");
            Permission readRole    = upsert("READ_ROLE",     "Voir les rôles",             "ROLES",       "READ");
            Permission updateRole  = upsert("UPDATE_ROLE",   "Modifier un rôle",           "ROLES",       "UPDATE");
            Permission deleteRole  = upsert("DELETE_ROLE",   "Supprimer un rôle",          "ROLES",       "DELETE");

            // Permission permissions
            Permission createPerm  = upsert("CREATE_PERMISSION", "Créer une permission",   "PERMISSIONS", "CREATE");
            Permission readPerm    = upsert("READ_PERMISSION",   "Voir les permissions",    "PERMISSIONS", "READ");
            Permission updatePerm  = upsert("UPDATE_PERMISSION", "Modifier une permission", "PERMISSIONS", "UPDATE");
            Permission deletePerm  = upsert("DELETE_PERMISSION", "Supprimer une permission","PERMISSIONS", "DELETE");

            // Quote permissions (demandes de devis)
            Permission readQuote   = upsert("READ_QUOTE",   "Voir les demandes de devis",      "QUOTES",   "READ");
            Permission updateQuote = upsert("UPDATE_QUOTE", "Modifier une demande de devis",   "QUOTES",   "UPDATE");
            Permission deleteQuote = upsert("DELETE_QUOTE", "Supprimer une demande de devis",  "QUOTES",   "DELETE");

            // Preferred vendor permissions (candidatures fournisseurs)
            Permission readVendor   = upsert("READ_VENDOR",   "Voir les candidatures fournisseurs",      "VENDORS", "READ");
            Permission updateVendor = upsert("UPDATE_VENDOR", "Modifier une candidature fournisseur",    "VENDORS", "UPDATE");
            Permission deleteVendor = upsert("DELETE_VENDOR", "Supprimer une candidature fournisseur",   "VENDORS", "DELETE");

            // Session permissions (gestion des connexions actives)
            Permission readSession   = upsert("READ_SESSION",   "Voir les sessions actives",  "SESSIONS", "READ");
            Permission deleteSession = upsert("DELETE_SESSION", "Révoquer une session",        "SESSIONS", "DELETE");

            // Application permissions (candidatures / recrutement)
            Permission readApp   = upsert("READ_APPLICATION",   "Voir les candidatures",       "APPLICATIONS", "READ");
            Permission updateApp = upsert("UPDATE_APPLICATION", "Modifier une candidature",    "APPLICATIONS", "UPDATE");
            Permission deleteApp = upsert("DELETE_APPLICATION", "Supprimer une candidature",   "APPLICATIONS", "DELETE");

            // Attendance permissions (présence / pointage QR)
            Permission createAttCode = upsert("CREATE_ATTENDANCE_CODE", "Générer le code QR de présence", "ATTENDANCE", "CREATE");
            Permission readAtt   = upsert("READ_ATTENDANCE",   "Voir les présences",                  "ATTENDANCE", "READ");
            Permission updateAtt = upsert("UPDATE_ATTENDANCE", "Configurer les horaires de référence","ATTENDANCE", "UPDATE");
            Permission deleteAtt = upsert("DELETE_ATTENDANCE", "Supprimer une présence",              "ATTENDANCE", "DELETE");

            // Employee data visibility permissions
            Permission readEmpContact   = upsert("READ_EMPLOYEE_CONTACT",   "Voir les coordonnées des employés (email, téléphone)", "EMPLOYEES", "READ_CONTACT");
            Permission readEmpSensitive = upsert("READ_EMPLOYEE_SENSITIVE", "Voir les données RH sensibles (salaire, NIF, bancaire, personnel)", "EMPLOYEES", "READ_SENSITIVE");

            // Notification settings permissions (activer/désactiver les notifications par action)
            Permission readNotifSettings   = upsert("READ_NOTIFICATION_SETTINGS",   "Voir les paramètres de notifications",       "NOTIFICATIONS", "READ");
            Permission updateNotifSettings = upsert("UPDATE_NOTIFICATION_SETTINGS", "Configurer les notifications par action",    "NOTIFICATIONS", "UPDATE");

            // Blog permissions (articles / actualités)
            Permission createBlog = upsert("CREATE_BLOG", "Créer un article de blog",    "BLOG", "CREATE");
            Permission readBlog   = upsert("READ_BLOG",   "Voir les articles de blog",   "BLOG", "READ");
            Permission updateBlog = upsert("UPDATE_BLOG", "Modifier un article de blog", "BLOG", "UPDATE");
            Permission deleteBlog = upsert("DELETE_BLOG", "Supprimer un article de blog","BLOG", "DELETE");

            Set<Permission> allPermissions = Set.of(
                    createEmp, readEmp, updateEmp, deleteEmp,
                    createUser, readUser, updateUser, deleteUser,
                    createRole, readRole, updateRole, deleteRole,
                    createPerm, readPerm, updatePerm, deletePerm,
                    readQuote, updateQuote, deleteQuote,
                    readVendor, updateVendor, deleteVendor,
                    readSession, deleteSession,
                    readApp, updateApp, deleteApp,
                    createAttCode, readAtt, updateAtt, deleteAtt,
                    readEmpContact, readEmpSensitive,
                    readNotifSettings, updateNotifSettings,
                    createBlog, readBlog, updateBlog, deleteBlog);

            // ADMIN role – all permissions
            Role admin = roleRepo.findByName("ADMIN").orElseGet(() -> {
                Role r = new Role("ADMIN");
                r.setDescription("Accès complet à toutes les fonctionnalités");
                return r;
            });
            if (admin.getDescription() == null) admin.setDescription("Accès complet à toutes les fonctionnalités");
            admin.setSystem(true);
            admin.setPermissions(allPermissions);
            roleRepo.save(admin);

            // USER role – read employees only
            Role user = roleRepo.findByName("USER").orElseGet(() -> {
                Role r = new Role("USER");
                r.setDescription("Accès en lecture seule aux employés");
                return r;
            });
            if (user.getDescription() == null) user.setDescription("Accès en lecture seule aux employés");
            user.setSystem(true);
            user.setPermissions(Set.of(readEmp));
            roleRepo.save(user);

            // Default Departments
            for (String name : new String[]{"Commercial", "Finance", "IT", "Marketing", "Opérations", "RH"}) {
                if (!departmentRepo.existsByNameIgnoreCase(name)) {
                    Department d = new Department();
                    d.setName(name);
                    departmentRepo.save(d);
                }
            }

            // Default Positions
            for (String name : new String[]{"Comptable", "Développeur", "Directeur", "Manager", "Responsable RH", "Technicien"}) {
                if (!positionRepo.existsByNameIgnoreCase(name)) {
                    Position p = new Position();
                    p.setName(name);
                    positionRepo.save(p);
                }
            }

            // Default CompanySettings (only if not yet created)
            if (companySettingsRepo.count() == 0) {
                CompanySettings cs = new CompanySettings();
                cs.setCompanyName("SecoGroupe");
                cs.setCompanyEmail("contact@secogroupe.com");
                cs.setCompanyPhone("+33 1 23 45 67 89");
                cs.setWebsite("www.secogroupe.com");
                cs.setAddress("12 Rue de la Paix, 75001 Paris");
                cs.setTimezone("Europe/Paris");
                cs.setDateFormat("dd/MM/yyyy");
                cs.setLanguage("fr");
                companySettingsRepo.save(cs);
            }
        };
    }

    private Permission upsert(String name, String description, String module, String action) {
        Permission p = permRepo.findByName(name).orElseGet(() -> new Permission(name));
        if (p.getDescription() == null) p.setDescription(description);
        if (p.getModule() == null) p.setModule(module);
        if (p.getAction() == null) p.setAction(action);
        p.setSystem(true); // permission seedée → protégée
        return permRepo.save(p);
    }
}
