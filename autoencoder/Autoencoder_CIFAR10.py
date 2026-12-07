import torch
import torch.nn as nn
import torch.optim as optim
from torchvision import datasets, transforms
from torch.utils.data import DataLoader, TensorDataset
import numpy as np
import matplotlib.pyplot as plt

# 1. Configuración del dispositivo (GPU si está disponible, si no CPU)
device = torch.device("cuda" if torch.cuda.is_available() else "cpu")
print(f"Usando dispositivo: {device}")

# 2. Descarga del dataset desde internet (CIFAR-10: imágenes RGB de 32x32)
transform = transforms.Compose([
    transforms.ToTensor()  # Convierte a tensor y normaliza valores al rango [0, 1]
])

train_dataset_raw = datasets.CIFAR10(root='./data', train=True, download=True, transform=transform)
test_dataset_raw  = datasets.CIFAR10(root='./data', train=False, download=True, transform=transform)

# (Opcional) Guardar el dataset como archivo .npy igual que en la práctica original
X_train_np = train_dataset_raw.data.transpose((0, 3, 1, 2)).astype(np.float32) / 255.0
np.save('entrenamiento.npy', X_train_np)
print(f"Archivo 'entrenamiento.npy' guardado con shape: {X_train_np.shape}")

# Creación de DataLoaders
batch_size = 64
train_loader = DataLoader(train_dataset_raw, batch_size=batch_size, shuffle=True)
test_loader  = DataLoader(test_dataset_raw, batch_size=batch_size, shuffle=False)

# 3. Definición del Autoencoder Convolucional (adaptado a 3 canales RGB y 32x32 px)
class ConvAutoencoder(nn.Module):
    def __init__(self, latent_dim=128):
        super(ConvAutoencoder, self).__init__()
        
        # Encoder: [Batch, 3, 32, 32] -> [Batch, 64, 4, 4] -> Vector latente
        self.encoder = nn.Sequential(
            nn.Conv2d(3, 16, kernel_size=3, stride=2, padding=1),   # -> [16, 16, 16]
            nn.ReLU(),
            nn.Conv2d(16, 32, kernel_size=3, stride=2, padding=1),  # -> [32, 8, 8]
            nn.ReLU(),
            nn.Conv2d(32, 64, kernel_size=3, stride=2, padding=1),  # -> [64, 4, 4]
            nn.ReLU(),
            nn.Flatten(),                                           # -> 64 * 4 * 4 = 1024
            nn.Linear(64 * 4 * 4, latent_dim)
        )
        
        # Decoder: Vector latente -> [Batch, 64, 4, 4] -> [Batch, 3, 32, 32]
        self.decoder = nn.Sequential(
            nn.Linear(latent_dim, 64 * 4 * 4),
            nn.ReLU(),
            nn.Unflatten(1, (64, 4, 4)),
            nn.ConvTranspose2d(64, 32, kernel_size=3, stride=2, padding=1, output_padding=1), # -> [32, 8, 8]
            nn.ReLU(),
            nn.ConvTranspose2d(32, 16, kernel_size=3, stride=2, padding=1, output_padding=1), # -> [16, 16, 16]
            nn.ReLU(),
            nn.ConvTranspose2d(16, 3, kernel_size=3, stride=2, padding=1, output_padding=1),  # -> [3, 32, 32]
            nn.Sigmoid()  # Salida en [0, 1]
        )

    def forward(self, x):
        z = self.encoder(x)
        x_recon = self.decoder(z)
        return x_recon, z

# 4. Inicialización del modelo, función de pérdida y optimizador
latent_dim = 128
model = ConvAutoencoder(latent_dim=latent_dim).to(device)
criterion = nn.MSELoss()
optimizer = optim.Adam(model.parameters(), lr=1e-3)

# 5. Entrenamiento
epochs = 15
model.train()

for epoch in range(epochs):
    total_loss = 0.0
    for imgs, _ in train_loader:
        imgs = imgs.to(device)
        
        optimizer.zero_grad()
        outputs, _ = model(imgs)
        loss = criterion(outputs, imgs)
        loss.backward()
        optimizer.step()
        
        total_loss += loss.item()
        
    avg_loss = total_loss / len(train_loader)
    print(f"Época [{epoch+1}/{epochs}] - Pérdida (MSE): {avg_loss:.6f}")

# 6. Evaluación y visualización (Original vs. Espacio Latente vs. Reconstruida)
model.eval()
with torch.no_grad():
    dataiter = iter(test_loader)
    images, _ = next(dataiter)
    images = images.to(device)
    reconstructed, latent_vectors = model(images)

# Pasar tensores a CPU y formato NumPy [N, H, W, C] para matplotlib
images_np = images.cpu().numpy().transpose((0, 2, 3, 1))
recon_np  = reconstructed.cpu().numpy().transpose((0, 2, 3, 1))
latent_np = latent_vectors.cpu().numpy()

n_samples = 6
fig, axes = plt.subplots(3, n_samples, figsize=(15, 7))

for i in range(n_samples):
    # Fila 1: Imagen Original
    axes[0, i].imshow(images_np[i])
    axes[0, i].set_title("Original")
    axes[0, i].axis("off")
    
    # Fila 2: Representación del Vector Latente
    axes[1, i].bar(range(latent_dim), latent_np[i], color='steelblue', width=1.0)
    axes[1, i].set_title(f"Latente ({latent_dim}D)")
    axes[1, i].set_xticks([])
    axes[1, i].set_yticks([])
    
    # Fila 3: Imagen Reconstruida
    axes[2, i].imshow(recon_np[i])
    axes[2, i].set_title("Reconstruida")
    axes[2, i].axis("off")

plt.tight_layout()
plt.show()