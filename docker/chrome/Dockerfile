FROM selenoid/vnc_chrome:128.0

USER root

# Устанавливаем unzip (и clean up после)
RUN apt-get update && apt-get install -y unzip wget && apt-get clean && rm -rf /var/lib/apt/lists/*

# Удаляем старые chrome и chromedriver
RUN rm -f /usr/bin/google-chrome /usr/bin/chromedriver && \
    rm -rf /opt/google/chrome

# Устанавливаем новую версию Chrome
RUN mkdir -p /opt/google/chrome && \
    wget -q https://storage.googleapis.com/chrome-for-testing-public/140.0.7339.80/linux64/chrome-linux64.zip -O /tmp/chrome.zip && \
    unzip /tmp/chrome.zip -d /tmp/ && \
    mv /tmp/chrome-linux64/* /opt/google/chrome/ && \
    ln -s /opt/google/chrome/chrome /usr/bin/google-chrome && \
    rm -rf /tmp/chrome.zip /tmp/chrome-linux64

# Устанавливаем новую версию chromedriver
RUN wget -q https://storage.googleapis.com/chrome-for-testing-public/140.0.7339.80/linux64/chromedriver-linux64.zip -O /tmp/chromedriver.zip && \
    unzip /tmp/chromedriver.zip -d /tmp/ && \
    mv /tmp/chromedriver-linux64/chromedriver /usr/bin/chromedriver && \
    chmod +x /usr/bin/chromedriver && \
    rm -rf /tmp/chromedriver.zip /tmp/chromedriver-linux64

USER selenium