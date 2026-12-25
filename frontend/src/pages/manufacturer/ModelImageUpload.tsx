import {useState} from "react";
import axios from "axios";
import {t} from "../../types/translations.ts";

type ModelImageUploadProps = {
    modelId: string;
    modelName: string;
    editingLocked: boolean;
}

export default function ModelImageUpload({modelId, modelName, editingLocked}: ModelImageUploadProps) {

    const [file, setFile] = useState<File | null>(null);
    const [hasImage, setHasImage] = useState<boolean>(true);
    const [imageVersion, setImageVersion] = useState<number>(0);
    const [imageMessage, setImageMessage] = useState<string>("");
    const [imageError, setImageError] = useState<string>("");

    async function handleImageUpload() {
        if (!file) {
            return;
        }
        setImageMessage("");
        setImageError("");

        const formData = new FormData();
        formData.append("file", file);

        try {
            await axios.post(`/api/models/${modelId}/image`, formData);
            setImageMessage("Foto gespeichert");
            setHasImage(true);
            setImageVersion(imageVersion + 1);
        } catch (error) {
            if (axios.isAxiosError(error)) {
                setImageError(error.response?.data?.detail ?? "Fehler beim Hochladen des Fotos");
            }
        }
    }

    function handleImageError() {
        setHasImage(false);
    }

    return (
        <>
            {hasImage && <img src={`/api/models/${modelId}/image?v=${imageVersion}`} alt={modelName}
                              className="product-image" onError={handleImageError}/>}
            {!(editingLocked && hasImage) && (
                <>
                    <label>{t("Foto (JPG oder PNG, max. 2 MB)")}
                        <input type="file" accept="image/jpeg,image/png"
                               onChange={e => setFile(e.target.files?.[0] ?? null)}/>
                    </label>
                    <button disabled={!file} type="button" onClick={handleImageUpload}>
                        {t("Foto hochladen")}
                    </button>
                </>
            )}
            {imageError && <p style={{color: 'red'}}>{t(imageError)}</p>}
            {imageMessage && <p>{t(imageMessage)}</p>}
        </>
    );
}
