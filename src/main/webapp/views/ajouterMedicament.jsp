<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <title>Formulaire Médicament</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="layout">
    <%@ include file="/views/sidebar.jsp" %>
    <div class="main-content">

        <div class="topbar">
            <h1>${medicament == null ? 'Ajouter un médicament' : 'Modifier le médicament'}</h1>
        </div>

        <div class="form-card">
            <form method="post" action="${pageContext.request.contextPath}/medicaments">
                <input type="hidden" name="action"
                       value="${medicament == null ? 'ajouter' : 'modifier'}"/>
                <input type="hidden" name="id" value="${medicament.id}"/>

                <div class="form-row">
                    <div class="form-group">
                        <label>Nom du médicament</label>
                        <input type="text" name="nom"
                               value="${medicament.nom}" placeholder="ex: Paracétamol" required/>
                    </div>
                    <div class="form-group">
                        <label>Catégorie</label>
                        <select name="categorie">
                            <option>Analgésique</option>
                            <option>Antibiotique</option>
                            <option>Anti-inflammatoire</option>
                            <option>Antiviral</option>
                            <option>Autre</option>
                        </select>
                    </div>
                </div>

                <div class="form-row">
                    <div class="form-group">
                        <label>Prix (FCFA)</label>
                        <input type="number" name="prix" step="0.01"
                               value="${medicament.prix}" placeholder="ex: 500" required/>
                    </div>
                    <div class="form-group">
                        <label>Quantité en stock</label>
                        <input type="number" name="quantite"
                               value="${medicament.quantite}" placeholder="ex: 100" required/>
                    </div>
                </div>

                <div class="form-group">
                    <label>Description</label>
                    <textarea name="description" rows="3"
                              placeholder="Description du médicament...">${medicament.description}</textarea>
                </div>

                <div class="form-actions">
                    <a href="${pageContext.request.contextPath}/medicaments"
                       class="btn">Annuler</a>
                    <button type="submit" class="btn btn-primary">Enregistrer</button>
                </div>
            </form>
        </div>
    </div>
</div>
</body>
</html>