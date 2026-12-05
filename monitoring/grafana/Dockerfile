FROM grafana/grafana:11.3.0

USER root
COPY provisioning /etc/grafana/provisioning
COPY dashboards /var/lib/grafana/dashboards
RUN chown -R 472:0 /etc/grafana/provisioning /var/lib/grafana/dashboards

USER 472

ENV PORT=3000
ENV PROMETHEUS_URL=http://prometheus:9090
ENV GF_USERS_ALLOW_SIGN_UP=false
ENV GF_AUTH_ANONYMOUS_ENABLED=false
EXPOSE 3000

HEALTHCHECK --interval=30s --timeout=5s --start-period=30s --retries=3 \
  CMD wget -qO- "http://127.0.0.1:${PORT}/api/health" || exit 1

ENTRYPOINT ["/bin/sh", "-c"]
CMD ["export GF_SERVER_HTTP_PORT=${PORT} && exec /run.sh"]
