export default {
    extends: ['@commitlint/config-conventional'],
    rules: {
        'subject-case': [0],
        'subject-full-stop': [0],
        'header-max-length': [2, 'always', 200],
        'body-max-line-length': [0],
        // Body lines with an issue reference (e.g. "floci-gcp#482") are parsed as footer
        'footer-max-line-length': [0],
    }
};