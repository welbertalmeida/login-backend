document.addEventListener('DOMContentLoaded', () => {
  // Configuração da API - Backend Java
  const API_BASE_URL = 'http://localhost:3003';
  const TUTORIAIS_API_URL = `${API_BASE_URL}/tutoriais`;
  
  const videoContainer = document.querySelector('.row');
  const searchForm = document.querySelector('form'); 
  const searchInput = document.getElementById("searchInput"); 
  const durationButton = document.getElementById("filterByDuration"); 
  const allButton = document.getElementById("showAll"); 

  // Serviço de API
  const tutorialService = {
    // Buscar todos os tutoriais
    getAll: () => {
      return fetch(TUTORIAIS_API_URL)
        .then(response => {
          if (!response.ok) throw new Error('Erro ao buscar tutoriais');
          return response.json();
        });
    },

    // Buscar tutoriais por título
    searchByTitle: (titulo) => {
      return fetch(`${TUTORIAIS_API_URL}/buscar/${encodeURIComponent(titulo)}`)
        .then(response => {
          if (!response.ok) throw new Error('Erro ao buscar tutoriais');
          return response.json();
        });
    }
  };

  function createVideoCard(video) {
    const colDiv = document.createElement('div');
    colDiv.className = 'col-md-4 mb-4';

    // Gerar thumbnail do YouTube
    const thumbnailUrl = video.youtubeId 
      ? `https://img.youtube.com/vi/${video.youtubeId}/hqdefault.jpg`
      : '/assets/images/default-thumbnail.jpg'; // Fallback image

    colDiv.innerHTML = `
      <div class="video-thumbnail">
        <a href="${video.url || '#'}" target="_blank">
          <img src="${thumbnailUrl}" alt="${video.titulo}" class="img-fluid">
          ${video.duracao ? `<span class="duration-badge">${video.duracao}min</span>` : ''}
        </a>
      </div>
      <a href="${video.url || '#'}" class="url-title" target="_blank">
        <p class="video-title">${video.titulo || 'Sem título'}</p>
      </a>
      <p class="video-details">${video.descricao || 'Sem descrição'}</p>
    `;

    return colDiv;
  }

  async function fetchVideos(searchQuery = "", filterByDuration = false) {
    try {
      showLoading(true);
      
      let videos;
      
      if (searchQuery) {
        // Buscar por título usando endpoint específico
        videos = await tutorialService.searchByTitle(searchQuery);
      } else {
        // Buscar todos os tutoriais
        videos = await tutorialService.getAll();
      }

      // Limpar container
      videoContainer.innerHTML = "";

      let filteredVideos = videos;

      // Filtro adicional no frontend (caso a busca do backend não seja suficiente)
      if (searchQuery && filteredVideos.length > 0) {
        filteredVideos = filteredVideos.filter(video =>
          video.titulo && video.titulo.toLowerCase().includes(searchQuery.toLowerCase()) ||
          video.descricao && video.descricao.toLowerCase().includes(searchQuery.toLowerCase()) ||
          (video.youtubeId && video.youtubeId.toLowerCase().includes(searchQuery.toLowerCase()))
        );
      }

      // Ordenar por duração se solicitado
      if (filterByDuration) {
        filteredVideos.sort((a, b) => (b.duracao || 0) - (a.duracao || 0));
      } else {
        // Ordenar por data de criação (mais recentes primeiro)
        filteredVideos.sort((a, b) => new Date(b.dataCriacao || 0) - new Date(a.dataCriacao || 0));
      }

      // Renderizar vídeos
      if (filteredVideos.length === 0) {
        videoContainer.innerHTML = `
          <div class="col-12 text-center py-5">
            <i class="bi bi-film display-1 text-muted"></i>
            <h4 class="mt-3 text-muted">Nenhum tutorial encontrado</h4>
            <p class="text-muted">Tente ajustar os termos da busca ou verificar se existem tutoriais cadastrados.</p>
          </div>
        `;
      } else {
        filteredVideos.forEach(video => {
          const videoCard = createVideoCard(video);
          videoContainer.appendChild(videoCard);
        });
        
        // Mostrar contagem de resultados
        showResultsCount(filteredVideos.length, searchQuery);
      }

    } catch (error) {
      console.error('Erro ao carregar tutoriais:', error);
      videoContainer.innerHTML = `
        <div class="col-12 text-center py-5">
          <i class="bi bi-exclamation-triangle display-1 text-danger"></i>
          <h4 class="mt-3 text-danger">Erro ao carregar tutoriais</h4>
          <p class="text-muted">Não foi possível conectar com o servidor. Tente novamente mais tarde.</p>
          <button class="btn btn-primary mt-3" onclick="fetchVideos()">
            <i class="bi bi-arrow-clockwise"></i> Tentar Novamente
          </button>
        </div>
      `;
    } finally {
      showLoading(false);
    }
  }

  // Função para mostrar contagem de resultados
  function showResultsCount(count, searchQuery = "") {
    const existingCounter = document.getElementById('resultsCounter');
    if (existingCounter) {
      existingCounter.remove();
    }

    if (searchQuery) {
      const counter = document.createElement('div');
      counter.id = 'resultsCounter';
      counter.className = 'alert alert-info mt-3';
      counter.innerHTML = `
        <i class="bi bi-info-circle me-2"></i>
        ${count} tutorial${count !== 1 ? 's' : ''} encontrado${count !== 1 ? 's' : ''} 
        para "${searchQuery}"
      `;
      
      const container = document.querySelector('.container');
      const row = document.querySelector('.row');
      container.insertBefore(counter, row);
    }
  }

  // Função para mostrar/ocultar loading
  function showLoading(show) {
    let loading = document.getElementById('loadingTutoriais');
    
    if (!loading && show) {
      loading = document.createElement('div');
      loading.id = 'loadingTutoriais';
      loading.className = 'text-center py-4';
      loading.innerHTML = `
        <div class="spinner-border text-primary" role="status">
          <span class="visually-hidden">Carregando...</span>
        </div>
        <p class="mt-2 text-muted">Carregando tutoriais...</p>
      `;
      videoContainer.appendChild(loading);
    } else if (loading && !show) {
      loading.remove();
    }
  }

  // Event Listeners
  if (searchForm) {
    searchForm.addEventListener('submit', (event) => {
      event.preventDefault();
      const searchQuery = searchInput.value.trim();
      fetchVideos(searchQuery);
    });
  }

  if (durationButton) {
    durationButton.addEventListener('click', () => {
      const searchQuery = searchInput ? searchInput.value.trim() : "";
      fetchVideos(searchQuery, true);
    });
  }

  if (allButton) {
    allButton.addEventListener('click', () => {
      if (searchInput) searchInput.value = "";
      fetchVideos();
    });
  }

  // Adicionar CSS para badges de duração
  const style = document.createElement('style');
  style.textContent = `
    .duration-badge {
      position: absolute;
      bottom: 8px;
      right: 8px;
      background: rgba(0, 0, 0, 0.8);
      color: white;
      padding: 2px 6px;
      border-radius: 4px;
      font-size: 0.75rem;
      font-weight: bold;
    }
    .video-thumbnail {
      position: relative;
    }
    .video-thumbnail img {
      border-radius: 8px;
      transition: transform 0.3s ease;
    }
    .video-thumbnail:hover img {
      transform: scale(1.05);
    }
    .video-title {
      font-weight: 600;
      margin-top: 8px;
      margin-bottom: 4px;
      color: #333;
      text-decoration: none;
    }
    .url-title:hover .video-title {
      color: #007bff;
      text-decoration: underline;
    }
    .video-details {
      color: #666;
      font-size: 0.9rem;
      line-height: 1.4;
    }
  `;
  document.head.appendChild(style);

  // Carregar tutoriais inicialmente
  fetchVideos();
});

// Tornar fetchVideos global para o botão "Tentar Novamente"
window.fetchVideos = function(searchQuery = "", filterByDuration = false) {
  const event = new Event('DOMContentLoaded');
  document.dispatchEvent(event);
};