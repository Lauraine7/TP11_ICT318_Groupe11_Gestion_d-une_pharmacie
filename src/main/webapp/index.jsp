<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <title>Pharmacie - Dashboard</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<div class="layout">

    <%@ include file="/views/sidebar.jsp" %>

    <div class="main-content">
        <div class="topbar">
            <h1>Tableau de bord</h1>
            <span class="badge-active">Actif</span>
        </div>

        <!-- Cartes statistiques -->
        <div class="stats-grid">
            <div class="stat-card">
                <span class="stat-label">Médicaments</span>
                <span class="stat-value">248</span>
                <span class="stat-sub">+12 ce mois</span>
            </div>
            <div class="stat-card">
                <span class="stat-label">Ventes du jour</span>
                <span class="stat-value">34</span>
                <span class="stat-sub blue">15 000 FCFA</span>
            </div>
            <div class="stat-card">
                <span class="stat-label">Stock faible</span>
                <span class="stat-value orange">8</span>
                <span class="stat-sub orange">à réapprovisionner</span>
            </div>
            <div class="stat-card">
                <span class="stat-label">Fournisseurs</span>
                <span class="stat-value">12</span>
                <span class="stat-sub">actifs</span>
            </div>
        </div>

        <!-- Tableau récent -->
        <div class="section-header">
            <h2>Médicaments récents</h2>
            <a href="${pageContext.request.contextPath}/medicaments?action=formulaire" class="btn btn-primary">+ Ajouter</a>
        </div>

        <table class="table">
            <thead>
                <tr>
                    <th>Nom</th><th>Catégorie</th>
                    <th>Prix</th><th>Stock</th><th>Statut</th>
                </tr>
            </thead>
            <tbody>
                <tr>
                    <td>Paracétamol</td><td>Analgésique</td>
                    <td>500 FCFA</td><td>100</td>
                    <td><span class="pill green">En stock</span></td>
                </tr>
                <tr>
                    <td>Amoxicilline</td><td>Antibiotique</td>
                    <td>2500 FCFA</td><td>8</td>
                    <td><span class="pill orange">Stock faible</span></td>
                </tr>
                <tr>
                    <td>Ibuprofène</td><td>Anti-inflammatoire</td>
                    <td>750 FCFA</td><td>0</td>
                    <td><span class="pill red">Rupture</span></td>
                </tr>
            </tbody>
        </table>
    </div>
</div>

</body>
</html>