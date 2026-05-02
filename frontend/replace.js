const fs = require('fs');
const path = require('path');

const dir = __dirname;
const targetCdn = '<script src="https://cdn.tailwindcss.com"></script>';
const replacement = '<link rel="stylesheet" href="css/output.css">\n    <link rel="stylesheet" href="css/style.css">';

fs.readdirSync(dir).forEach(file => {
    if (file.endsWith('.html')) {
        const filePath = path.join(dir, file);
        let content = fs.readFileSync(filePath, 'utf8');
        if (content.includes(targetCdn)) {
            // Remove duplicates of style.css if it already exists
            if (content.includes('href="css/style.css"')) {
                content = content.replace(targetCdn, '<link rel="stylesheet" href="css/output.css">');
            } else {
                content = content.replace(targetCdn, replacement);
            }
            console.log(`Updated ${file}`);
            fs.writeFileSync(filePath, content);
        }
    }
});
