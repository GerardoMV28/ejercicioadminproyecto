FROM prom/prometheus:v2.55.1

USER root
COPY prometheus.yml /etc/prometheus/prometheus.yml
COPY alert_rules.yml /etc/prometheus/alert_rules.yml
RUN chown -R nobody:nobody /etc/prometheus

USER nobody

ENV PORT=9090
EXPOSE 9090

HEALTHCHECK --interval=30s --timeout=5s --start-period=20s --retries=3 \
  CMD wget -qO- "http://127.0.0.1:${PORT}/-/healthy" || exit 1

ENTRYPOINT ["/bin/sh", "-c"]
CMD ["exec /bin/prometheus --config.file=/etc/prometheus/prometheus.yml --storage.tsdb.path=/prometheus --storage.tsdb.retention.time=15d --web.listen-address=0.0.0.0:${PORT} --web.enable-lifecycle"]
