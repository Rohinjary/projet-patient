<?php
declare(strict_types=1);

$apiUrl = 'http://localhost:8080/cabinet/api/patient/fiche';

function esc(string|int|float|null $valeur): string
{
    return htmlspecialchars((string) ($valeur ?? ''), ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
}

function afficherErreur(int $statut, string $message): never
{
    http_response_code($statut);
    ?>
    <!doctype html>
    <html lang="fr">
    <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Fiche patient</title>
    </head>
    <body>
        <h1>Fiche indisponible</h1>
        <p><?= esc($message) ?></p>
    </body>
    </html>
    <?php
    exit;
}

header('Content-Type: text/html; charset=UTF-8');
header('Cache-Control: no-store');

$chemin = parse_url($_SERVER['REQUEST_URI'] ?? '', PHP_URL_PATH);
if (!is_string($chemin) || !preg_match('~^/patient/([1-9][0-9]*)$~D', $chemin, $correspondances)) {
    afficherErreur(404, 'Page introuvable.');
}
$id = filter_var($correspondances[1], FILTER_VALIDATE_INT, [
    'options' => ['min_range' => 1, 'max_range' => 2147483647],
]);
if ($id === false) {
    afficherErreur(404, 'Identifiant patient invalide.');
}

$contexte = stream_context_create(['http' => ['timeout' => 5, 'follow_location' => 0]]);
$texte = @file_get_contents($apiUrl . '?' . http_build_query(['id' => $id]), false, $contexte);
if ($texte === false) {
    afficherErreur(502, 'Impossible de joindre le service des fiches patient. Réessaie dans un instant.');
}

try {
    $fiche = json_decode($texte, true, 512, JSON_THROW_ON_ERROR);
} catch (JsonException) {
    afficherErreur(502, 'Le service des fiches patient a renvoyé une réponse illisible.');
}
if ($fiche === null) {
    afficherErreur(404, 'Patient introuvable.');
}
if (!is_array($fiche) || !is_array($fiche['patient'] ?? null) || !is_array($fiche['consultations'] ?? null)) {
    afficherErreur(502, 'Le service des fiches patient a renvoyé une fiche incomplète.');
}

$patient = $fiche['patient'];
$consultations = $fiche['consultations'];
?>
<!doctype html>
<html lang="fr">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Fiche patient</title>
    <style>
        body { margin: 0; color: #172b32; background: #f2f6f5; font: 1rem/1.5 system-ui, sans-serif; }
        main { max-width: 48rem; margin: auto; padding: 1.25rem; }
        h1, h2, h3 { line-height: 1.2; }
        article { background: white; border: 1px solid #d7e3e0; border-radius: .75rem; padding: 1rem; margin-block: 1rem; }
        dl { display: grid; grid-template-columns: repeat(auto-fit, minmax(9rem, 1fr)); gap: .75rem; }
        dt { font-weight: 600; }
        dd { margin: 0; overflow-wrap: anywhere; }
    </style>
</head>
<body>
<main>
    <h1>Fiche patient</h1>
    <article>
        <h2><?= esc($patient['prenom'] ?? null) ?> <?= esc($patient['nom'] ?? null) ?></h2>
        <dl>
            <div><dt>Date de naissance</dt><dd><?= esc($patient['dateNaissance'] ?? null) ?></dd></div>
            <div><dt>Sexe</dt><dd><?= esc($patient['sexe'] ?? null) ?></dd></div>
            <div><dt>Adresse</dt><dd><?= esc($patient['adresse'] ?? null) ?></dd></div>
            <div><dt>Téléphone</dt><dd><?= esc($patient['telephone'] ?? null) ?></dd></div>
            <div><dt>E-mail</dt><dd><?= esc($patient['email'] ?? null) ?></dd></div>
        </dl>
    </article>

    <h2>Historique des consultations</h2>
    <?php if ($consultations === []): ?>
        <p>Aucune consultation enregistrée.</p>
    <?php endif; ?>
    <?php foreach ($consultations as $consultation): ?>
        <article>
            <h3><?= esc($consultation['dateHeure'] ?? null) ?></h3>
            <dl>
                <div><dt>Médecin</dt><dd><?= esc($consultation['medecin'] ?? null) ?></dd></div>
                <div><dt>Établissement</dt><dd><?= esc($consultation['etablissement'] ?? null) ?></dd></div>
                <div><dt>Température</dt><dd><?= esc($consultation['temperature'] ?? null) ?> °C</dd></div>
                <div><dt>Pouls</dt><dd><?= esc($consultation['pouls'] ?? null) ?> bpm</dd></div>
                <div><dt>Tension</dt><dd><?= esc($consultation['tensionSystolique'] ?? null) ?>/<?= esc($consultation['tensionDiastolique'] ?? null) ?></dd></div>
                <div><dt>Poids</dt><dd><?= esc($consultation['poids'] ?? null) ?> kg</dd></div>
            </dl>
            <h4>Ordonnance</h4>
            <?php if (empty($consultation['ordonnance'])): ?>
                <p>Aucun médicament prescrit.</p>
            <?php else: ?>
                <ul>
                    <?php foreach ($consultation['ordonnance'] as $ligne): ?>
                        <li><?= esc($ligne['medicament'] ?? null) ?> · <?= esc($ligne['prisesParJour'] ?? null) ?>
                            prise(s) par jour pendant <?= esc($ligne['dureeJours'] ?? null) ?> jour(s)</li>
                    <?php endforeach; ?>
                </ul>
            <?php endif; ?>
        </article>
    <?php endforeach; ?>
</main>
</body>
</html>
