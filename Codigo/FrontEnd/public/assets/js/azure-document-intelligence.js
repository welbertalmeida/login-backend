// azure-document-intelligence.js - Versão Corrigida para Estrutura Invoice

class AzureDocumentIntelligence {
    constructor(endpoint, apiKey) {
        this.endpoint = endpoint.replace(/\/$/, '');
        this.apiKey = apiKey;
    }

    async processDocument(pdfFile) {
        try {
            console.log('Iniciando processamento do documento...');
            
            // Usa prebuilt-invoice para faturas
            const result = await this.tryAnalyzeWithModel(pdfFile, 'prebuilt-invoice');
            const extractedData = this.extractFinancialData(result);
            
            console.log('Dados extraídos:', extractedData);
            
            return {
                success: true,
                dados: extractedData
            };
            
        } catch (error) {
            console.error('Erro ao processar documento:', error);
            return {
                success: false,
                error: error.message
            };
        }
    }

    async tryAnalyzeWithModel(pdfFile, modelId) {
        const url = `${this.endpoint}/formrecognizer/documentModels/${modelId}:analyze?api-version=2023-07-31`;
        
        const arrayBuffer = await this.fileToArrayBuffer(pdfFile);
        
        console.log(`Enviando para modelo: ${modelId}`);
        
        const response = await fetch(url, {
            method: 'POST',
            headers: {
                'Ocp-Apim-Subscription-Key': this.apiKey,
                'Content-Type': 'application/octet-stream',
            },
            body: arrayBuffer
        });

        if (!response.ok) {
            throw new Error(`Erro com modelo ${modelId}: ${response.status}`);
        }

        const operationLocation = response.headers.get('Operation-Location');
        if (!operationLocation) {
            throw new Error('Operation-Location não encontrado');
        }

        return await this.getAnalysisResult(operationLocation);
    }

    async getAnalysisResult(operationLocation) {
        let attempts = 0;
        const maxAttempts = 30;
        
        while (attempts < maxAttempts) {
            await this.delay(1000);
            
            const response = await fetch(operationLocation, {
                method: 'GET',
                headers: {
                    'Ocp-Apim-Subscription-Key': this.apiKey,
                }
            });

            if (!response.ok) {
                throw new Error(`Erro ao obter resultado: ${response.status}`);
            }

            const result = await response.json();
            
            console.log(`Status: ${result.status}`);
            
            if (result.status === 'succeeded') {
                return result;
            } else if (result.status === 'failed') {
                throw new Error('Análise falhou');
            }
            
            attempts++;
        }
        
        throw new Error('Tempo limite excedido');
    }

    extractFinancialData(analysisResult) {
        const extractedData = {
            valor: null,
            descricao: null,
            categoria: 'outros',
            data: null,
            estabelecimento: null
        };

        try {
            console.log('Estrutura completa do analysisResult:', analysisResult);
            
            // Extrai dos documentos estruturados
            if (analysisResult.analyzeResult?.documents?.length > 0) {
                const document = analysisResult.analyzeResult.documents[0];
                console.log('Documento estruturado:', document);
                
                this.extractFromInvoiceFields(document.fields, extractedData);
            }

        } catch (error) {
            console.warn('Erro na extração:', error);
        }

        return extractedData;
    }

    extractFromInvoiceFields(fields, extractedData) {
        console.log('Campos disponíveis:', Object.keys(fields));
        
        // Extrai VALOR TOTAL da fatura
        if (fields.InvoiceTotal) {
            extractedData.valor = this.extractValueFromCurrencyField(fields.InvoiceTotal);
            console.log('Valor extraído do InvoiceTotal:', extractedData.valor);
        }
        
        // Extrai DATA da fatura
        if (fields.InvoiceDate) {
            extractedData.data = this.extractValueFromDateField(fields.InvoiceDate);
            console.log('Data extraída do InvoiceDate:', extractedData.data);
        }
        
        // Extrai ESTABELECIMENTO/VENDEDOR
        if (fields.VendorName) {
            extractedData.estabelecimento = this.extractValueFromStringField(fields.VendorName);
            console.log('Estabelecimento extraído do VendorName:', extractedData.estabelecimento);
        }
        
        // Extrai CLIENTE (pode ser útil para descrição)
        if (fields.CustomerName) {
            const customerName = this.extractValueFromStringField(fields.CustomerName);
            console.log('Cliente extraído do CustomerName:', customerName);
        }
        
        // Extrai ITENS para compor a descrição
        if (fields.Items && fields.Items.valueArray) {
            const itemsDescription = this.extractItemsDescription(fields.Items.valueArray);
            if (itemsDescription) {
                extractedData.descricao = itemsDescription;
                console.log('Descrição dos itens:', extractedData.descricao);
            }
        }
        
        // Define a descrição padrão se não encontrou nos itens
        if (!extractedData.descricao) {
            extractedData.descricao = extractedData.estabelecimento ? 
                `Fatura - ${extractedData.estabelecimento}` : 
                'Pagamento de fatura';
        }
        
        // Define categoria baseada no estabelecimento
        if (extractedData.estabelecimento) {
            extractedData.categoria = this.inferCategory(extractedData.estabelecimento.toLowerCase());
        }
    }

    extractValueFromCurrencyField(field) {
        console.log('Campo currency:', field);
        
        // Para campo do tipo currency com valueCurrency
        if (field.valueCurrency) {
            const amount = field.valueCurrency.amount;
            console.log('Valor monetário encontrado:', amount);
            return amount;
        }
        
        // Fallback: tenta extrair do content
        if (field.content) {
            const value = this.parseCurrency(field.content);
            console.log('Valor extraído do content:', value);
            return value;
        }
        
        return null;
    }

    extractValueFromDateField(field) {
        console.log('Campo date:', field);
        
        // Para campo do tipo date com valueDate
        if (field.valueDate) {
            console.log('Data encontrada:', field.valueDate);
            return field.valueDate; // Já vem no formato YYYY-MM-DD
        }
        
        // Fallback: tenta extrair do content
        if (field.content) {
            const date = this.parseDate(field.content);
            console.log('Data extraída do content:', date);
            return date;
        }
        
        return null;
    }

    extractValueFromStringField(field) {
        console.log('Campo string:', field);
        
        // Para campo do tipo string
        if (field.valueString) {
            console.log('String encontrada:', field.valueString);
            return field.valueString;
        }
        
        // Fallback: usa o content
        if (field.content) {
            console.log('String do content:', field.content);
            return field.content;
        }
        
        return null;
    }

    extractItemsDescription(itemsArray) {
        if (!itemsArray || itemsArray.length === 0) return null;
        
        const descriptions = [];
        
        for (const item of itemsArray) {
            if (item.valueObject) {
                const itemFields = item.valueObject;
                
                // Tenta extrair descrição do item
                if (itemFields.Description) {
                    const description = this.extractValueFromStringField(itemFields.Description);
                    if (description) {
                        descriptions.push(description);
                    }
                }
                
                // Tenta extrair nome do produto
                if (itemFields.ProductCode) {
                    const productCode = this.extractValueFromStringField(itemFields.ProductCode);
                    if (productCode && !descriptions.includes(productCode)) {
                        descriptions.push(productCode);
                    }
                }
            }
        }
        
        return descriptions.length > 0 ? `Itens: ${descriptions.join(', ')}` : null;
    }

    parseCurrency(currencyString) {
        if (!currencyString) return null;
        
        try {
            // Remove tudo exceto números e vírgula, depois substitui vírgula por ponto
            const cleanString = currencyString.toString()
                .replace(/[^\d,]/g, '')
                .replace(',', '.');
            
            const value = parseFloat(cleanString);
            console.log(`Parse currency: "${currencyString}" -> "${cleanString}" -> ${value}`);
            return isNaN(value) ? null : value;
        } catch (e) {
            console.warn('Erro ao fazer parse currency:', e);
            return null;
        }
    }

    parseDate(dateString) {
        if (!dateString) return null;
        
        try {
            // Para formato DD/MM/YYYY
            if (dateString.includes('/')) {
                const parts = dateString.split('/');
                if (parts.length === 3) {
                    const day = parts[0].padStart(2, '0');
                    const month = parts[1].padStart(2, '0');
                    const year = parts[2];
                    const formattedDate = `${year}-${month}-${day}`;
                    console.log(`Parse date: "${dateString}" -> "${formattedDate}"`);
                    return formattedDate;
                }
            }
            
            // Tenta como Date nativo
            const date = new Date(dateString);
            if (!isNaN(date.getTime())) {
                const formattedDate = date.toISOString().split('T')[0];
                console.log(`Parse date nativo: "${dateString}" -> "${formattedDate}"`);
                return formattedDate;
            }
        } catch (e) {
            console.warn('Erro ao converter data:', e);
        }
        
        return null;
    }

    inferCategory(establishmentName) {
        const categories = {
            'alimentação': ['restaurante', 'lanchonete', 'padaria', 'supermercado', 'mercado'],
            'transporte': ['uber', 'taxi', 'ônibus', 'combustível', 'posto'],
            'serviços': ['conta', 'luz', 'água', 'internet', 'telefone', 'energia'],
            'vestuário': ['loja', 'roupa', 'calçado', 'moda'],
            'outros': []
        };

        for (const [category, keywords] of Object.entries(categories)) {
            for (const keyword of keywords) {
                if (establishmentName.includes(keyword)) {
                    console.log(`Categoria inferida: ${category} (palavra-chave: ${keyword})`);
                    return category;
                }
            }
        }
        
        return 'outros';
    }

    fileToArrayBuffer(file) {
        return new Promise((resolve, reject) => {
            const reader = new FileReader();
            reader.onload = () => resolve(reader.result);
            reader.onerror = reject;
            reader.readAsArrayBuffer(file);
        });
    }

    delay(ms) {
        return new Promise(resolve => setTimeout(resolve, ms));
    }
}