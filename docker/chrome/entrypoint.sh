#!/bin/bash
set -e

echo "==== Chrome version ===="
google-chrome --headless=new --no-sandbox --version || echo "Chrome not found"

echo "==== Chromedriver version ===="
chromedriver --version || echo "Chromedriver not found"

exit 0