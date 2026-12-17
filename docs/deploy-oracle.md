# Deploy LingoFlix backend on Oracle Cloud Always Free

Goal: the FastAPI backend runs 24/7 for $0, reachable from the phone over HTTPS.
No home computer needed. Same files also work on Hetzner/Fly/VPS.

## 1. Create the free server (manual, ~10 min, needs your Oracle account)
1. Oracle Cloud Console -> Compute -> Instances -> Create instance.
2. Image: Ubuntu 24.04. Shape: Ampere A1 Flex (Always Free), 2 OCPU / 12 GB.
   If capacity is unavailable, try another availability domain/region or 1 OCPU / 6 GB.
3. Add your SSH public key. Note the public IP.
4. Networking: open ingress TCP 80 and 443 in the VCN security list
   (and on the instance: `sudo iptables -I INPUT 6 -p tcp --dport 80 -j ACCEPT`,
   same for 443, then `sudo netfilter-persistent save` if available).

## 2. Domain (needed for free HTTPS)
Point a DNS A record (e.g. `api.yourdomain.com`) at the public IP.
No domain? Use a free DuckDNS subdomain. Caddy gets the certificate automatically.

## 3. Install Docker and clone
```bash
ssh ubuntu@<public-ip>
curl -fsSL https://get.docker.com | sudo sh
sudo usermod -aG docker $USER && newgrp docker
git clone https://github.com/007-007-007-007/lingo-flix.git
cd lingo-flix/backend
```

## 4. Secrets (on the server only, never in git)
```bash
cp .env.example .env
# edit .env: set DOMAIN=api.yourdomain.com,
# LINGO_SECRET_KEY=$(openssl rand -hex 32), LINGO_API_KEY=$(openssl rand -hex 24),
# LINGO_ENVIRONMENT=production, plus any LLM/OpenSubtitles keys you use.
chmod 600 .env
```
Rotate any key that was ever committed to the repo before reusing it here.

## 5. Run
```bash
docker compose -f docker-compose.yml -f docker-compose.prod.yml up -d --build
curl https://api.yourdomain.com/health
```

## 6. Point the app at it
In the Android app settings, set the server URL to `https://api.yourdomain.com/`
and the API key to the same `LINGO_API_KEY` value.

## Updates and backup
```bash
git pull && docker compose -f docker-compose.yml -f docker-compose.prod.yml up -d --build
# backup the SQLite volume:
docker run --rm -v backend_lingo_data:/data -v $PWD:/backup alpine tar czf /backup/lingo-data.tgz -C /data .
```
